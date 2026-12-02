# 03 业务文档

业务版说明与增量 SQL（**不进**脚手架 `01-project-init/sql/ddl.sql`）。

目标：

1. **快速了解业务** — 链路、表、场景、调度、管理端  
2. **方便后续 AI coding** — 包路径、枚举、依赖顺序、分步验收写清楚  

## 约定

| 类型 | 规则 |
|------|------|
| 业务说明 | `prd-{业务名}.md`（例：推送 = [`prd-push.md`](prd-push.md)） |
| SQL | 放在 [`sql/`](sql/)，按版本命名（例：`v1-notice.sql`） |
| 文档目录 | **不按**业务再分子目录；文件名体现业务即可 |
| 代码包 | 仍按业务包划分（如 `scheduler/push`、`domain/push`），与文档文件命名无关 |

## 本期

| 文档 / SQL | 说明 |
|------------|------|
| [prd-push.md](prd-push.md) | 业务推送（HOT/EDGING/RECALL，对齐 app-vd 裁剪） |
| [prd-push-import.md](prd-push-import.md) | 文案/视频原生导入导出 + 工具箱 VD 迁移（离线补语言 / GCS 转存） |
| [sql/v1-toolbox.sql](sql/v1-toolbox.sql) | 工具箱菜单 + 推送视频导入导出按钮 |
| [sql/v1-notice.sql](sql/v1-notice.sql) | `biz_notice_*`（含 video）+ 推送字典（热门/擦边/召回）+ 菜单 |
| [prd-ads.md](prd-ads.md) | 广告用户判定（AF 归因 + 防审核 Redis + 按包控制） |
| [sql/v1-ads-user-control.sql](sql/v1-ads-user-control.sql) | `biz_ads_user_control` +「用户数据」下菜单（Step 1） |
| [prd-biz-config.md](prd-biz-config.md) | 业务配置：快捷书签 / 域名黑名单 + 客户端 Sys/User/PushData |
| [sql/v1-biz-config.sql](sql/v1-biz-config.sql) | `biz_shortcut_bookmark` / `biz_domain_blacklist` + 一级「业务配置」菜单 |

## 与脚手架关系

- 推送**通道脚手架**（凭证、队列、FCM/APNS、统计、延迟监控）见 [01-project-init](../01-project-init/README.md) / [scaffold-debt](../01-project-init/scaffold-debt.md)。  
- 本目录只覆盖**业务入队与运营配置**；新环境先导脚手架 DDL/DML，再执行本目录对应版本 SQL。
