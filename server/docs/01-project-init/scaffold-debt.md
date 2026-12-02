# 脚手架已知债（封版登记）

登记时间：推送脚手架收齐（push B1～B5）同期（历史源：ClapFinder）。  
性质：**不阻塞业务开发**；开业务前可不改。后续空窗或专项再清。

相关主路径：admin / api / push + `igg-common`；推送能力已齐（入队/消费/无效 token/统计/APNS 细节/延迟与队列监控）。  
已明确后置、不在本表重复展开：**正式业务批量入队产品化**、**出网 proxy（按需）**。

---

## 1. `javax.annotation.Resource` → `jakarta`（机械迁移）

Boot3 命名空间；改 import 即可。全仓仅剩下列 **6 处**（`javax.sql.DataSource` 为 JDK API，勿改）。

| 模块 | 文件 |
|------|------|
| igg-api | `com.igg.api.service.user.UserService` |
| igg-api | `com.igg.api.service.sys.BizTokenService` |
| igg-api | `com.igg.api.manager.file.FileUploadManager` |
| igg-api | `com.igg.api.manager.user.DeviceManager` |
| igg-system | `com.igg.admin.system.service.impl.SysUserServiceImpl` |
| igg-system | `com.igg.admin.system.controller.system.SysOssController` |

建议：封版后顺手一轮，或业务 PR 中顺带改。

---

## 2. `igg-common` 清理软确认 / 软 FIX（默认停放）

清理规则回顾：FORMAT + 确认无引用的 DELETE 已落地；下列为 **需确认或牵面大** 的项，约定 **KEEP / 后置**。

### 2.1 架构 / 边界

| 项 | 说明 |
|----|------|
| mybatis → satoken 硬依赖 | api 经 mybatis 传递引入 Sa-Token；改 optional/拆依赖牵面大 |
| `GlobalExceptionHandler` 注册归属 | 类在 `igg-common-satoken`，却在 **security** 的 `AutoConfiguration.imports` 注册；宜迁回 satoken imports |
| `LoginHelper` 疑似死 API | admin 登录工具面偏宽，删前需再确认全仓引用 |
| `IcMsgSendUtil` 凭证外迁 | core 硬编码 IC HTTP/签名 → 配置化（安全债，非业务阻塞） |
| lock4j | 有依赖/yml，业务几乎未用 `@Lock4j` |

### 2.2 oss

| 项 | 说明 |
|----|------|
| GCS 若干 public API / 公私桶同配置 / ACL | 语义与配置相关，勿当死代码删 |
| zip `ContentType` 后缀带点 vs 无点 | 小一致性问题 |
| DomainUtil / 硬编码桶域名 | 跨 api/core，属配置硬化 |

### 2.3 encrypt

| 项 | 说明 |
|----|------|
| MyBatis 字段加密 / SM2·SM4 等 | yml/注解 SPI，暂无业务字段也保留 |
| `removeEncryptor`、未用 hash / generateKey | 可删但未最终确认 |
| `EncryptResponseBodyWrapper` 写死 CORS `*` | 宜交全局 CORS，需统一策略后再改 |
| 拦截器 `plugin` / `proceed` 设计 | 改 wrap 可能坏，先保留并靠注释标明 |

### 2.4 excel

| 项 | 说明 |
|----|------|
| 枚举转换 / 合并 / 下拉 / 模板等 | 公共 API 面，无引用 ≠ 可删 |
| `DefaultExcelResult.getAnalysis()` 异常时返回 `""` | 行为疑点 |
| `ExcelBigNumberConvert` 可能 NPE | 小健壮性 |

### 2.5 log / idempotent / ratelimiter

| 项 | 说明 |
|----|------|
| `@Log` + `LoginHelper.getLoginUser()` 未登录 NPE | 健壮性 |
| log 模块绑 satoken | 模块耦合气味 |
| idempotent / ratelimiter 配置顺序、并发 Context | 行为类，未改 |

### 2.6 web / es / redis（摘要）

| 项 | 说明 |
|----|------|
| api 双 FilterConfig、prod 拦截器打 token | 安全 / 重复注册气味 |
| `EsConnectivityChecker.isHealthy` 无调用方 | bean 在、方法闲 |
| Redis 大量未用工具方法 | 工具面保留；`QueueUtils` / yml `redisQueue` **已明确 KEEP** |

### 2.7 已明确 KEEP（勿再当债清掉）

- `SnakeIdUtil`
- `QueueUtils` + yml `redisQueue`
- AppConfig path、`User.getInfo` / `getJson`

---

## 3. 建议后续优先级（有空再做）

1. `javax` → `jakarta`（§1，半小时级）  
2. IC 凭证外迁（安全）  
3. `GlobalExceptionHandler` 注册归属  
4. 其余按触达模块再挑  

业务开发过程中若踩到某条，再从本表勾掉并改代码即可。
