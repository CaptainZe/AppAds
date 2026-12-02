# PRD · 广告用户判定（prd-ads）

> 给人快速读懂链路；给 AI coding 的包路径 / 表 / 分步顺序。  
> 对齐 VD `AdsController#checkUserType` + init 防审核标记 / `dpForce`；**不用**字典 `ADS_TEST_PARAM` / `DEEP_LINK_CONTROL_PARAM` / `DEEP_LINK_TEST_PARAM`，改为业务表 `biz_ads_user_control` + admin 配置。

---

## 1. 一句话

客户端上报 AF `campaign` / `afStatus`，服务端判定是否广告用户；结合 Redis「非广告」标记防审核误走广告逻辑；**仅最终判定为广告（1）时**回写 `biz_user.user_type`（及 ES）。

---

## 2. 端到端链路

```text
admin「用户数据 → 广告用户控制」
  └── CRUD biz_ads_user_control（按 packageId；无 ALL）

/api/enter/init
  └── 读启用中的包配置
        ├─ Redis 整包 Set：无人数上限，sadd(userId)
        ├─ Redis 包+版本 Set：scard < threshold 时才 sadd(userId)
        │   （仅写 Redis，与库中 user_type 无关）
        └─ header.deviceId 命中 dp_force_device_ids（换行）→ 响应 dpForce=1，否则 0

/api/ads/checkUserType（campaign + afStatus）
  ├── 启用配置下，命中 force_user_ids → 直接返回 force_user_type（不写库）
  ├── 若不在 test_user_ids，且命中「整包 Set」或「包+版本 Set」任一
  │     → 强制 userType=0（防审核），不写库
  ├── 否则 campaign 有效 → 1
  ├── 否则 afStatus 非空且 ≠ Organic（忽略大小写）→ 1
  └── 否则 → 0
        └─ 仅当结果 == 1：更新 biz_user.user_type + ES，清用户缓存
```

---

## 3. 相对 VD 的裁剪 / 差异（必须遵守）

| 项 | VD | CF |
|----|-----|-----|
| 配置来源 | 字典 `DEEP_LINK_CONTROL_PARAM` | **表 `biz_ads_user_control`**，admin 配置 |
| `ADS_TEST_PARAM` 测试后门 | 字典全局 | **表字段** `force_user_ids` + `force_user_type`（按包；多人 `\|`） |
| `DEEP_LINK_TEST_PARAM` / init `dpForce` | 字典全局 deviceIds | **表字段** `dp_force_device_ids`（按包；**换行**分隔；启用配置命中 → init `dpForce=1`） |
| 非广告 Redis | `DpRedisService`（Jedis） | **现有 `RedisUtils` / Redisson Set**（`AdsMarkRedisHelper`） |
| Redis 维度 | 仅 packageName + appVersion | **整包一份（不限人数）+ 包+版本一份（限 threshold）** |
| check 结果写库 | 接口本身不写 | **仅结果为 1 时写** `user_type` + ES |
| 业务 SQL | 与主库混放 | **`03-business/sql/`**，不进脚手架 ddl |
| 配置是否支持 ALL | 字典全局 | **不支持 ALL**；一包一条 `uk_package_id` |

`checkCampaignValid` 规则与 VD 保持一致（长度、空格、`.` / `_` 段数等）。

---

## 4. 表模型（见 `sql/v1-ads-user-control.sql`）

### 4.1 `biz_ads_user_control` — 按包广告用户 / 防审核控制

| 字段 | 说明 |
|------|------|
| `package_id` | 归属包；**唯一**；**不支持** `"0"` ALL |
| `threshold` | **仅**约束「包+版本」Redis Set 人数上限；默认 `20`；整包 Set **不受此限** |
| `test_user_ids` | 白名单 userId，`\|` 分隔；名单内用户**不受**非广告 Set 强制为 0 |
| `force_user_ids` | 测试后门 userId，`\|` 分隔；命中则**直接返回** `force_user_type`（跳过防审核/campaign/afStatus；**不写库**） |
| `force_user_type` | 后门返回类型：`0`自然 / `1`广告（`UserTypeEnum`） |
| `dp_force_device_ids` | 测试设备 id，**换行**分隔（`varchar(2000)`）；命中则 init 响应 `dpForce=1`（外网测 DP） |
| `status` | `1` 启用 / `0` 停用（后端 `EnableStatusEnum`；admin 字典 `biz_enable_status`） |
| `create_time` / `update_time` | 毫秒时间戳 |

无启用配置或 `status=0`：init **不**写 Redis 标记、`dpForce` 恒为 `0`；`checkUserType` **不**走防审核强制 0（仍走 campaign / afStatus）。

init 响应字段：`dp_force`（`YesOrNoEnum`：`0`/`1`），解析见 `AdsUserControlService.parseDeviceIds`。

---

## 5. 枚举与字段约定

已有：

```text
UserTypeEnum.NATURE(0, "自然用户")
UserTypeEnum.AD(1, "广告用户")
```

字典 `user_type`（脚手架种子）仅展示用；判定结果写入 `biz_user.user_type`。

`checkUserType` 响应：`userType` = `0` | `1`（与上枚举 code 一致）。

---

## 6. Redis

| Key | 说明 |
|-----|------|
| `ads_marked_as_none_{packageName}` | 整包「非广告」集合；**不限**人数；init 每次可 sadd |
| `ads_marked_as_none_{packageName}_{appVersion}` | 包+版本集合；仅 `scard < threshold` 时 sadd |
| `igg.key-prefix` | 与现网一致（脚手架 `cf_`）；**Redisson NameMapper 自动拼接**，业务勿手写前缀 |

实现用 `RedisUtils.getClient().getSet(...)` / `AdsMarkRedisHelper`，**禁止**新建 Jedis/`DpRedisService`。

标记数据**只在 Redis**，与 `biz_user.user_type` 无关；admin 可展示 `scard` / 清空（可选，Step 里拆）。

---

## 7. 代码落点（AI 请按此建包）

| 端 | 建议包 / 路径 |
|----|----------------|
| SQL | `03-business/sql/v1-ads-user-control.sql`（表 +「用户数据」下菜单） |
| mybatis domain | `com.igg.mybatis.domain.ads.AdsUserControl` |
| api | `controller.ads.AdsController`；`manager.ads.AdsManager`；`AdsUserControlService` / `AdsMarkRedisHelper`；init 在 `UserLogicManager` |
| admin | `controller` / `service` / `domain.bo|vo`；ui `views/business/user/adsUserControl/index` |
| 用户类型 | 已有 `UserTypeEnum`；写库走现有 `UserService` + `UserEsService` |

接口风格对齐现有 api：`R<>` + Bo/Vo + `LoginApiHelper.getHeaderRequest()`（勿照抄 VD `MainRequest`）。

建议路径：

```text
POST /api/ads/checkUserType
Body: { campaign, afStatus }
→ { userType }
```

---

## 8. 管理端「用户数据」

父菜单已有 **用户数据**（`menu_id=2200`）。新增子页：

| 页 | component 建议 | 权限前缀建议 |
|----|----------------|--------------|
| 广告用户控制 | `business/user/adsUserControl/index` | `business:adsUserControl:*` |

能力：

1. 按包 CRUD `biz_ads_user_control`（包下拉 **无 ALL**；一包一条）  
2. 展示该包整包 / 各版本 Redis Set 人数；支持清空整包或某一版本 key（不做单 userId 剔除）  

超级管理员默认可见；普通角色配 `sys_role_menu`。

---

## 9. 依赖的已有能力（勿重做）

| 能力 | 位置 |
|------|------|
| 用户类型枚举 | `UserTypeEnum` |
| 进端 init | `EnterController` / `UserLogicManager.appInit` |
| 用户写库 / ES / 清缓存 | `UserService` / `UserEsService` |
| Redis | `RedisUtils` |
| 包配置下拉 | 现有 package 选择（无 ALL） |

---

## 10. 实施分步（Step 0 之后）

| Step | 内容 | 验收 |
|------|------|------|
| **0** | 本文档 | 文档可读；约定无歧义 ✅ |
| **1** | `sql/v1-ads-user-control.sql`（表 + 菜单种子） | SQL 可导入；一包一条 ✅ |
| **2** | 实体 / Mapper；api 读配置 + Redis 标记工具方法 | 编译通过；可按包查配置 ✅ |
| **3** | `UserLogicManager` init 写整包 + 包版本 Set | init 后 Redis 有成员；版本集受 threshold ✅ |
| **4** | `AdsController#checkUserType` + 写库仅当 1 | campaign/afStatus/防审核行为对齐；1 才改 `user_type` ✅ |
| **5** | admin CRUD + admin-ui 页 | 后台可配；无 ALL ✅ |

每步结束：**能编译**；相关逻辑可跑。说「继续 Step N」按上表做。

---

## 11. AI coding 检查清单

- [ ] 不把本表写进 `01-project-init/sql/ddl.sql`  
- [ ] 测试后门用表字段 `force_user_ids`/`force_user_type`（非字典 ADS_TEST）  
- [ ] init `dpForce` 用表字段 `dp_force_device_ids`（换行；非字典 DEEP_LINK_TEST）；仅启用包配置生效  
- [ ] 配置表一包一条；**禁止** ALL；表名 **`biz_ads_user_control`**  
- [ ] 整包 Set 不限人数；包+版本 Set 才用 `threshold`  
- [ ] Redis 用现有能力，无 Jedis/`DpRedisService`  
- [ ] 防审核标记与 `user_type` 库字段无关  
- [ ] `checkUserType` **仅结果为 1** 更新 DB + ES  
- [ ] `checkCampaignValid` 对齐 VD  
- [ ] 实体 / admin / ui 落在约定业务目录；接口用 CF `R` + Header 风格  

---

## 12. 参考

- SQL：[sql/v1-ads-user-control.sql](sql/v1-ads-user-control.sql)（Step 1）  
- 用户类型字典 / `biz_user`：[../01-project-init/sql/](../01-project-init/sql/)  
- VD（外部）：`AdsController#checkUserType` / `AdsManagerImpl` / `EnterController` init 非广告标记  
- 推送业务（无关但同目录约定）：[prd-push.md](prd-push.md)
