# 01 项目初始化（改脚手架必要值）

从**上一份可运行脚手架**复制出新项目时，按本文调整**产品身份**与运行配置。  
子模块目录名保持统一：`igg-admin`、`igg-api`、`igg-push`、`igg-common`、`igg-modules`（含 `igg-system` / `igg-generator`）——**不要改模块名**。

**本目录 = 通用换皮 / 改值手册**（不写死某一产品的现网数字）。  

**AppAds 本仓库**：具体取值与执行脚本在 [../00-init/](../00-init/README.md)，勿再填本目录的 `new-project-intake.txt`（保留为 KC 样例）。  
其它新产品可仍复制 [new-project-intake.txt](new-project-intake.txt) 按 checklist 改。  
本机或服务器怎么启动，见 02，不要与改值步骤混读。

---

## 怎么用

**若产品是 AppAds**：直接走 [00-init](../00-init/README.md)（`appads-local-intake.txt` + `apply_appads_local_init.py`）。

其它产品：

1. 复制 [new-project-intake.txt](new-project-intake.txt)（或清空后重填），写好新项目取值  
2. 按 [checklist.md](checklist.md) 改文件；旧值以**复制源仓库内实际字符串**为准（在仓内搜索），不要回写本手册的「示例」列  
3. 改完同步 `02-deploy`（服务名、端口、Nginx、域名、NLB token 等）  
4. 按 [本地环境部署与启动](../02-deploy/local-setup.md) 验证联调  

**不要**每个产品都去改 checklist / 本 README 里的「旧值」列——那是通用流程；产品差异只落在 intake + 02-deploy。

---

## 必改项总表（通用）

| 类别 | 项 | 源脚手架中的旧值 | 新项目（填 intake） |
|------|----|------------------|---------------------|
| Maven | `groupId` | 仓内 `pom.xml` 的 `com.igg.<old>` | `com.igg.<product>` |
| Maven | 父 `artifactId` / `<name>` | `<old>-boot` | `<product>-boot` |
| Maven | 父 `<description>` | 旧产品描述 | 新产品中英文描述 |
| Maven | `revision` | 源版本号 | 按新项目起始版本 |
| Maven | 子模块 `artifactId` | `igg-*` | **不改** |
| 运行名 / 前缀 | admin `igg.name` | `<old>-admin` | `<product>-admin` |
| 运行名 / 前缀 | `igg.key-prefix` / `PROJECT_PREFIX` | `<oldPrefix>_` | `<prefix>_`（建议一致） |
| NLB | api/push `NlbController.NLB_TOKEN` | 源项目 token | **新随机串**，勿复用 |
| 库与端口 | MySQL 库名 | 源库名 | 新库名；与 yml、SQL 一致 |
| 库与端口 | 内网 / 外网端口、Nginx listen | 源端口 | 与 intake、前端代理对齐；**同机须避开冲突** |
| 部署名 | systemd / 日志目录前缀 | 源前缀（如 `xx-admin`） | intake 中的部署前缀 |
| 推送 | Cert + PackageConfig | — | 私钥只入库，勿进仓 |
| 推送类型 | `PushDataTypeEnum` + 字典 | 源业务文案 | 按新产品类型改 code/文案 |
| 品牌 | 管理端标题 / `package.json` | 源标题 / 包名 | 新产品名 / 包名 |
| 品牌 | CDN / GCS / STORAGE | 源域名 / bucket | 新产品资源 |
| 环境敏感 | IC / prod DB·Redis·ES / jwt | 源或占位 | **人工填写**；勿沿用他项目密钥 |
| SQL | 默认管理员 | `admin` / `admin123` | 上线后改密 |

详表、涉及文件与验收见 [checklist.md](checklist.md)。SQL 见 [sql/README.md](sql/README.md)。

---

## 推荐修改顺序

1. **填 intake** — [new-project-intake.txt](new-project-intake.txt)  
2. **Maven 坐标** — [checklist §1](checklist.md#1-maven-坐标)  
3. **应用配置**（yml）— [checklist §2](checklist.md#2-应用配置)  
4. **常量前缀** — [checklist §3](checklist.md#3-常量前缀)  
5. **admin-ui** — [checklist §4](checklist.md#4-admin-ui)  
6. **SQL** — [checklist §5](checklist.md#5-sql)  
7. **业务差异**（推送类型等）— 按产品改枚举 / 字典 / `03-business`  
8. **同步 02-deploy** — 服务名、端口、Nginx、域名、NLB  

---

## 文档一览

| 文档 | 用途 |
|------|------|
| [new-project-intake.txt](new-project-intake.txt) | **本项目填写表**（具体取值；开新项目先填这个） |
| [checklist.md](checklist.md) | 通用分节详表：要改什么、涉及哪些文件、如何验收 |
| [scaffold-debt.md](scaffold-debt.md) | 封版已知债：javax→jakarta、common 软 FIX（不挡业务） |
| [sql/](sql/README.md) | DDL / DML 与导入顺序 |
| [02 部署](../02-deploy/README.md) | 本地 / 内网 / 外网如何启动（写本项目现网值） |

---

## 自动化（规划中）

后续可提供脚本：读 intake，对确定性字符串做批量替换（默认 `--dry-run`）。  
替换项与 [checklist.md](checklist.md) 对齐；密钥与真实环境地址仍人工填写。
