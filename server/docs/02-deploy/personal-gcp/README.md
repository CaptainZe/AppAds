# 个人 GCP 部署（AppAds 现网）

> 适用：自建 GCP 单机 prod，**不是**公司内网/外网 KC 样例。  
> Project：`anlan-tech-77` · VM：`appads-prod-1` · 域名：`*.anlan.ink`

## 现网速查

| 项 | 值 |
|----|-----|
| Zone | `us-west1-a` |
| 服务 | `ads-admin:8083` / `ads-api:8080` / `ads-push:8082` |
| 目录 | `/data/www/ads-{admin,api,push}` · jar：`ads-admin.jar` / `ads-api.jar` / `ads-push.jar` |
| 业务域名 | `https://admin.anlan.ink` · `https://api.anlan.ink` → LB **136.110.134.127** |
| 静态域名 | `https://static.anlan.ink` → LB **8.233.122.176** |
| GCS | `anlan-appads-gcs`（组织强制 **UBLA**；公开读靠桶 IAM `allUsers` Object Viewer） |
| OSS | `biz_cert.cert_key=oss_config_key`；代码上传**不写**对象 ACL |

本机 IDE 端口仍见 [00-init](../../00-init/README.md)（8181/8180/8182）；**机上 prod 用 8083/8080/8082**。

## 执行顺序

| 步 | 文档 |
|----|------|
| 1 | [01-cloud-foundation.md](01-cloud-foundation.md) — Project / API / 防火墙 / VM / `/data` |
| 2 | [02-middleware.md](02-middleware.md) — JDK21 / MySQL / Redis / ES / Nginx 骨架 |
| 3 | [03-services.md](03-services.md) — 三服务目录、env、systemd、传 jar |
| 4 | [04-gcs-cdn-lb.md](04-gcs-cdn-lb.md) — GCS、业务 LB、静态 CDN LB、证书 |
| 5 | [05-dns-nginx-domains.md](05-dns-nginx-domains.md) — DNS 实值、Nginx、`underscores_in_headers` |
| 6 | [06-ops.md](06-ops.md) — 发版、OSS、冒烟、常见坑 |

推送文案/视频导入与 VD 迁移见 [prd-push-import.md](../../03-business/prd-push-import.md)。

## 验收清单

- [ ] SSH 可达；`/data` 已挂载  
- [ ] MySQL `app_ads` / Redis / ES / Nginx 本机正常  
- [ ] `ads-admin` / `ads-api`（及按需 `ads-push`）`active`；本机端口在听  
- [ ] `admin` / `api` / `static` HTTPS 通；证书 `ACTIVE`  
- [ ] OSS：`oss client create success`；管理端上传 → `https://static.anlan.ink/...`  
- [ ]（可选）`POST /api/enter/init` 通（验签或调试 `sign_pass`）  
