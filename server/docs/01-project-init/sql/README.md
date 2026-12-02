# 脚手架 SQL

用于初始化管理端 / App API 所需库表与种子数据。  
库名等具体取值见 [new-project-intake.txt](../new-project-intake.txt)；改法见 [checklist · SQL](../checklist.md#5-sql)；本机导入与启动见 [本地部署](../../02-deploy/local-setup.md)。

## 文件

| 文件 | 说明 |
|------|------|
| [ddl.sql](ddl.sql) | 表结构（`DROP` + `CREATE`，脚手架全量基准） |
| [dml-seed.sql](dml-seed.sql) | 启动必需种子（菜单/角色/字典/配置/默认用户等） |
| [patch/20261111_package_config_push.sql](patch/20261111_package_config_push.sql) | **临时增量**：已有库补齐推送字段；新环境以 `ddl.sql` 为准，勿依赖长期保留 |

已去掉：`sys_oss` 样例数据（他项目 CDN）；旧表 `biz_feedback`（改为 `biz_user_feedback`）。无业务运行数据。

## biz 表（目标结构）

| 表 | 说明 |
|----|------|
| `biz_alloc_id` | 发号 |
| `biz_package_config` | 分包（含 `server_key`、推送 `push_cert_key` / APNS 字段；`igg-push` 脚手架必需） |
| `biz_app_copy` / `biz_app_config` / `biz_app_version` | 文案 / KV 参数 / 版本 |
| `biz_app_params` | 客户端参数（整包 config） |
| `biz_cert` | 凭证（`1-OSS`，`2-推送(FCM/APNS)`） |
| `biz_user` | 业务用户（精简字段） |
| `biz_user_feedback` | 用户反馈 |

`sys_*` / `gen_*` 未改。新库请 **全量**执行 ddl + dml；已有库可先跑上述 patch，再按需重导。

## 推送凭证配置（`igg-push`）

1. 管理端 **凭证管理**：新增 `cert_type = 2`（推送）；`cert_content` 为 FCM 服务账号 JSON 或 APNS `.p8` 文本。  
2. **分包配置**：`push_cert_key` = 上一步 `cert_key`；iOS 再填 `apns_team_id` / `apns_bundle_id` / `apns_key_id`。  
3. `igg-push` 加载条件：`push_cert_key` 非空（**不**按分包 `status` 过滤）；本地端口见 [local-setup §5.1](../../02-deploy/local-setup.md#51-可选启动推送-igg-push)。  
4. **安全**：私钥只放 `biz_cert`，仓库内勿提交 `fcm_*.json` / `.p8`。

## 菜单 component 约定

种子菜单与后续 admin-ui 目录对齐：

- `business/base/*` — packageConfig、appConfig、appCopy、appVersion、appParams、cert  
- `business/user/*` — user、userFeedback  

（前端页面迁目录在后续 Step 完成前，菜单可能暂时打不开对应页，属预期。）

## 导入顺序

```sql
CREATE DATABASE IF NOT EXISTS clap_finder DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE clap_finder;
-- 再依次执行 ddl.sql、dml-seed.sql（或用客户端导入）
```

库名需与 `application-*.yml` 中数据源一致（脚手架内网为 `clap_finder`）。

## 默认账号

| 用户名 | 密码 |
|--------|------|
| `admin` | `admin123` |

部门根节点名称固定为「默认」，新项目一般无需修改。
