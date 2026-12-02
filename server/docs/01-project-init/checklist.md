# 项目初始化清单（通用）

面向：**从上一份可运行脚手架开新项目时要改什么**（必改项明细 + 涉及文件）。  

- **具体取值**：填 [new-project-intake.txt](new-project-intake.txt)，不要把本文件改成某一产品的现网手册。  
- **旧值**：以复制源仓库内实际字符串为准（在仓内搜索 `groupId`、`key-prefix`、CDN 等）。  
- **启动 / 部署步骤**：见 [02 部署](../02-deploy/README.md)，本文件不含。  

总览与推荐顺序见 [README.md](README.md)。

---

## 1. Maven 坐标

### 要改什么

| 项 | 源脚手架中的旧值（在仓内搜） | 新项目（填 intake） |
|----|------------------------------|---------------------|
| `groupId` | `com.igg.<old>` | `com.igg.<product>` |
| 父 `artifactId` / `<name>` | `<old>-boot` | `<product>-boot` |
| 父 `<description>` | 旧产品描述 | 新产品中英文描述 |
| `revision` | 源版本 | 按新项目起始版本 |
| 子模块 `artifactId` | `igg-*`（含 `igg-system` / `igg-generator`） | **不改** |

说明：全仓所有 `pom.xml` 中的旧 `<groupId>`、以及 `<parent>` 里的父 `artifactId`，需一并替换。

### 涉及文件

**根与启动 / 聚合**

- `server/pom.xml`
- `server/igg-admin/pom.xml`
- `server/igg-api/pom.xml`
- `server/igg-push/pom.xml`
- `server/igg-common/pom.xml`
- `server/igg-modules/pom.xml`

**BOM**

- `server/igg-common/igg-common-bom/pom.xml`

**igg-common 子模块**

- `server/igg-common/igg-common-core/pom.xml`
- `server/igg-common/igg-common-web/pom.xml`
- `server/igg-common/igg-common-security/pom.xml`
- `server/igg-common/igg-common-satoken/pom.xml`
- `server/igg-common/igg-common-redis/pom.xml`
- `server/igg-common/igg-common-ratelimiter/pom.xml`
- `server/igg-common/igg-common-oss/pom.xml`
- `server/igg-common/igg-common-mybatis/pom.xml`
- `server/igg-common/igg-common-log/pom.xml`
- `server/igg-common/igg-common-idempotent/pom.xml`
- `server/igg-common/igg-common-excel/pom.xml`
- `server/igg-common/igg-common-es/pom.xml`
- `server/igg-common/igg-common-encrypt/pom.xml`

**igg-modules 子模块**

- `server/igg-modules/igg-system/pom.xml`
- `server/igg-modules/igg-generator/pom.xml`

共 **22** 个 `pom.xml`（含 `igg-push`）。改完后建议在 `server/` 下执行 `mvn -q -DskipTests validate`，并忽略或重新生成各模块的 `.flattened-pom.xml`。

### 验收

- 全仓 `pom.xml` 中无源脚手架旧坐标（`groupId` / 父 `artifactId`）
- 新坐标与 intake 一致

---

## 2. 应用配置

### 要改什么

| 项 | 源脚手架中的旧值（在仓内搜） | 新项目（填 intake） |
|----|------------------------------|---------------------|
| admin `igg.name` | `<old>-admin` | `<product>-admin` |
| api `igg.name` / `spring.application.name` | 多为 `igg-api` | 可保持或改产品名 |
| `igg.key-prefix` | `<oldPrefix>_` | `<prefix>_` |
| NLB `NLB_TOKEN`（api / push `NlbController`） | 源 token | **新随机串**，勿复用他项目 |
| MySQL 库名（debug/dev） | 源库名 | 新库名；host/账号按环境 |
| MySQL / Redis / ES（prod） | 源或占位 | 填正式环境，**勿沿用他项目密钥** |
| ES | ES 8；debug/dev 常无账密；prod 需账号密码 | 同策略，改 address 与 prod 凭证 |
| GCS `agent-domain` / `private-agent-domain` | 源 CDN | 新 CDN |
| GCS bucket | 源 bucket | 新 bucket |
| GCS `path` | 常 debug/dev=`common_dev`；prod=`common` | 按环境 path |
| `ic.project-id` / `user-id` / `room-id` | 源 IC | 填实际 IC；不配也能启动，告警会失败 |
| 端口（内网 debug/dev） | 源 admin/api/push | 与前端 `VITE_APP_BASE_URL`、intake 对齐 |
| 端口（外网 prod） | 源端口 | 按部署 / intake |
| admin `api-proxy.base-url` | 指向源 api 端口 | 指向新 api 端口 |
| admin-ui 代理目标 | 指向源 admin | 指向新 admin |
| logback `log.path` | `/data/logs/<old>-*` | `/data/logs/<prefix>-*` |
| 推送凭证 | Cert type=2 + `push_cert_key`（iOS APNS 三字段） | 私钥只入库，**禁止**进仓 |
| `sa-token.jwt-secret-key` | 按 intake（可「不变」） | 上线前须有有效值 |
| `api-decrypt` 公私钥 | 示例 RSA（默认关闭） | 开启时与前端成对更换 |

admin / api / **push** 均应具备 `application-debug|dev|prod.yml`。

### 涉及文件

**igg-admin**

- `server/igg-admin/src/main/resources/application.yml`
- `server/igg-admin/src/main/resources/application-debug.yml`
- `server/igg-admin/src/main/resources/application-dev.yml`
- `server/igg-admin/src/main/resources/application-prod.yml`
- `server/igg-admin/src/main/resources/logback-plus.xml`

**igg-api**

- `server/igg-api/src/main/resources/application.yml`
- `server/igg-api/src/main/resources/application-debug.yml`
- `server/igg-api/src/main/resources/application-dev.yml`
- `server/igg-api/src/main/resources/application-prod.yml`
- `server/igg-api/src/main/resources/logback-plus.xml`
- `server/igg-api/.../NlbController.java`（`NLB_TOKEN`）

**igg-push**

- `server/igg-push/src/main/resources/application.yml`
- `server/igg-push/src/main/resources/application-debug.yml`
- `server/igg-push/src/main/resources/application-dev.yml`
- `server/igg-push/src/main/resources/application-prod.yml`
- `server/igg-push/src/main/resources/logback-plus.xml`
- `server/igg-push/.../NlbController.java`（`NLB_TOKEN`）

**admin-ui（代理端口，与 admin 内网一致）**

- `admin-ui/.env.development`
- `admin-ui/.env.production`

### 验收

- 仓内无源产品库名 / 旧 `key-prefix` / 旧 CDN / 旧 NLB token（按复制源搜索确认）
- debug/dev 库名、前缀、GCS、IC 与 intake 一致
- 内网 / 外网端口与 intake、admin-ui 代理一致
- prod 中 DB/Redis/ES 已填；ES 含账号密码（push 可关 `easy-es`）
- 推送：仓库无 `fcm_*.json` / APNS 私钥；凭证走管理端 Cert + 分包 `push_cert_key`

---

## 3. 常量前缀

### 要改什么

| 项 | 源脚手架中的旧值（在仓内搜） | 新项目（填 intake） |
|----|------------------------------|---------------------|
| `Constants.PROJECT_PREFIX` | `<oldPrefix>_`（ES：`…_user_v1` / `…_device2uid` / `…_third2uid`） | `<prefix>_`；已有索引需迁移 |
| `igg.key-prefix`（yml，见 §2） | 同旧前缀 | 与 `PROJECT_PREFIX` 建议一致 |
| `BaseConstant.STORAGE_DOMAIN` | 源 GCS 直链前缀 | 新 GCS 直链前缀 |
| `BaseConstant.CDN_DOMAIN` | 源 CDN | 新 CDN |

说明：Redis 业务 key 模板（`RedisConstant`）不含产品名；隔离靠 yml `igg.key-prefix`。ES 索引名靠 `PROJECT_PREFIX`。

### 涉及文件

- `server/igg-common/igg-common-core/src/main/java/com/igg/common/core/constant/Constants.java`
- `server/igg-common/igg-common-core/src/main/java/com/igg/common/core/constant/BaseConstant.java`
- `server/igg-common/igg-common-core/src/main/java/com/igg/common/core/constant/RedisConstant.java`（业务 key 模板，一般**不必**按产品改）
- ES 实体（通过常量引用前缀，通常只改 `PROJECT_PREFIX` 即可）：
  - `server/igg-common/igg-common-es/src/main/java/com/igg/es/entity/UserEsEntity.java`
  - `server/igg-common/igg-common-es/src/main/java/com/igg/es/entity/DeviceToUidEntity.java`
  - `server/igg-common/igg-common-es/src/main/java/com/igg/es/entity/EsThirdToUid.java`
- `server/igg-admin/src/main/java/com/igg/admin/common/utils/ExportUrlUtil.java`（使用 `STORAGE_DOMAIN` / `CDN_DOMAIN`）

### 验收

- `PROJECT_PREFIX` / Redis `key-prefix` / ES 索引前缀与 intake 一致
- `STORAGE_DOMAIN` / `CDN_DOMAIN` 与 GCS 配置对齐

---

## 4. admin-ui

### 要改什么

| 项 | 源脚手架中的旧值（在仓内搜） | 新项目（填 intake） |
|----|------------------------------|---------------------|
| `VITE_APP_TITLE` | 源标题 | 产品中文（或英文）名 |
| `index.html` `<title>` | 源标题 | 与 TITLE 一致 |
| 侧栏 Logo 文案 | 读 `VITE_APP_TITLE` | 保持读 env，只改 env 即可 |
| 首页 `views/index.vue` | 源产品名 | 新产品名 |
| `package.json` name / description | 源包名 / 描述 | 新包名与描述 |
| `VITE_APP_PORT` / Nginx listen | 源端口 | 与 intake 一致；同机勿冲突 |
| `VITE_APP_BASE_URL` | 指向源 admin | 指向新 admin |
| `VITE_APP_RSA_*` / `VITE_APP_CLIENT_ID` | 示例密钥（加密默认关） | 开启加密时与后端成对更换 |
| `logo.png` / `favicon.ico` | 默认图，可替换 | 换品牌资源 |

平台业务页 `business/*`、`bizUser/*` 保留，一般不必因换品牌删除。

### 涉及文件

- `admin-ui/.env.development`
- `admin-ui/.env.production`
- `admin-ui/index.html`
- `admin-ui/package.json`
- `admin-ui/src/layout/components/Sidebar/Logo.vue`
- `admin-ui/src/views/index.vue`
- `admin-ui/src/assets/logo/logo.png`（可选）
- `admin-ui/public/favicon.ico`（可选）

### 验收

- 登录页、侧栏、浏览器标签、首页文案与 intake 一致
- 开发代理指向 admin 正确端口

---

## 5. SQL

### 要改什么

| 项 | 源脚手架中的旧值（在仓内搜） | 新项目（填 intake） |
|----|------------------------------|---------------------|
| 库名 | 源库名（与 yml 一致） | 新库名；先 `CREATE DATABASE` 再导入 |
| DDL / DML 路径 | `server/docs/01-project-init/sql/ddl.sql`、`dml-seed.sql` | 直接复用；biz 表以当前 DDL 为准 |
| 默认管理员 | `admin` / `admin123` | 上线后改密；哈希在 `dml-seed.sql` 的 `sys_user` |
| 部门根名称 | `默认` | **通常不改** |
| 业务菜单 component | `business/base/*`、`business/user/*` | 与 admin-ui 目录对齐 |
| `sys_oss` 样例 | 以当前种子为准 | 勿再导入他项目 CDN 样例 |

导入顺序：建库 → `ddl.sql` → `dml-seed.sql`。业务增量见 [03-business/sql](../03-business/sql/README.md)。说明见 [sql/README.md](sql/README.md)。

### 涉及文件

- `server/docs/01-project-init/sql/README.md`
- `server/docs/01-project-init/sql/ddl.sql`
- `server/docs/01-project-init/sql/dml-seed.sql`

### 验收

- 空库可完整导入；能用 `admin` / `admin123` 登录管理端
- 无他项目残留种子文案

---

## 6. 业务差异（按产品，非品牌机械替换）

换皮之外，常需按新产品改：

| 项 | 说明 |
|----|------|
| `PushDataTypeEnum` + 字典 `push_data_type` | code/文案按产品；同步 `03-business/sql` 与 PRD |
| 推送文案 / 任务配置 | 管理端配置或增量 SQL |
| OSS / 推送凭证 | **手动入库**，禁止私钥进仓 |

改完后同步 [02-deploy](../02-deploy/README.md)：`*-admin` / `*-api` / `*-push`、端口、Nginx、域名、NLB token、Git URL 等——**写本项目现网值**，与通用 checklist 分离。
