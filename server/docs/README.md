# AppAds 文档

可复用管理端 + App API 脚手架文档索引（本仓库产品：**AppAds**）。

## 目录

- [00 本机初始化（AppAds）](00-init/README.md) — intake + 换皮脚本  
  - [appads-local-intake.txt](00-init/appads-local-intake.txt)
  - [apply_appads_local_init.py](00-init/apply_appads_local_init.py)
- [01 项目初始化](01-project-init/README.md) — 通用换皮手册  
  - [new-project-intake.txt](01-project-init/new-project-intake.txt) — KC 样例（AppAds 请用 00-init）
  - [初始化清单](01-project-init/checklist.md)
  - [脚手架已知债](01-project-init/scaffold-debt.md)
  - [SQL（DDL / DML）](01-project-init/sql/README.md)
- [02 部署与启动](02-deploy/README.md)
  - [本地环境](02-deploy/local-setup.md)（IDE：8181/8180/8182，Vite 99）
  - [个人 GCP 现网](02-deploy/personal-gcp/README.md)（`anlan-tech-77` / `*.anlan.ink`）
- [03 业务文档](03-business/README.md) — `prd-*` 与增量 SQL
  - [prd-push](03-business/prd-push.md) · [prd-push-import](03-business/prd-push-import.md)
  - [prd-ads](03-business/prd-ads.md) · [prd-biz-config](03-business/prd-biz-config.md)
- [04 客户端 API](04-api/app-api.md)
