# 04 · GCS / 业务 LB / 静态 CDN LB

## 1. GCS 桶

| 项 | 现网 |
|----|------|
| 桶名 | `anlan-appads-gcs` |
| 位置 | `us`（multi-region） |
| 访问控制 | **Uniform（UBLA）** — 组织策略强制，不能改 Fine-grained |
| 公开读 | `allUsers` → Storage Object Viewer |

应用上传（`OssClient.upload`）**禁止**再写对象 ACL；公开读只靠桶 IAM。私有对象用 private 桶 + 签名 URL。

### 服务账号与 `biz_cert`

1. 创建专用 SA，授予桶读写（及签名所需权限）。  
2. 若组织禁止建密钥：临时放宽 `iam.disableServiceAccountKeyCreation`，建 JSON key 后建议再收紧。  
3. 管理端录入证书：`cert_key = oss_config_key`，内容为 SA JSON。  
4. 重启 admin/api，日志应有：`oss client create success`。

yml：

```yaml
google.storage.agent-domain: https://static.anlan.ink
google.storage.default-bucket: anlan-appads-gcs
# private-bucket / private-agent-domain 按实配
```

## 2. 业务 HTTPS LB（admin + api）

流量：`Client → HTTPS LB → VM:80 Nginx → 8083/8080`。

| 资源 | 现网名 / 值 |
|------|-------------|
| 保留 IP | `appads-biz-lb-ip` → **136.110.134.127** |
| Backend | `bs-appads-biz` → IG `ig-appads-prod` → `appads-prod-1:80` |
| URL map | `lb-appads-biz` |
| HTTPS tip / FR | `tip-appads-biz` / `fr-appads-biz-https` |
| HTTP→HTTPS | `lb-appads-biz-http-redirect` + `fr-appads-biz-http` |
| 证书 | `cert-appads-biz`（托管：`admin.anlan.ink` + `api.anlan.ink`） |

证书用 **Compute 托管 SSL**（`gcloud compute ssl-certificates`），不是 Certificate Manager。

```bash
gcloud compute ssl-certificates describe cert-appads-biz --global \
  --format="yaml(managed.status,managed.domainStatus)"
```

DNS 指向 LB 且可见后状态应为 `ACTIVE`。

## 3. 静态 CDN LB（GCS）

| 资源 | 现网名 / 值 |
|------|-------------|
| Backend bucket | `bb-appads-static`（CDN on，`CACHE_ALL_STATIC`） |
| 保留 IP | `appads-static-lb-ip` → **8.233.122.176** |
| URL map | `lb-appads-static` |
| 证书 | `cert-appads-static`（`static.anlan.ink`） |

```bash
gcloud compute ssl-certificates describe cert-appads-static --global \
  --format="yaml(managed.status,managed.domainStatus)"
curl -I https://static.anlan.ink/
```

根路径可能返回 GCS XML 列表，属正常；对象用完整 path 访问。

## 4. 多域名与 IP

- **同套业务 LB**：`admin` / `api` **共用**一个 VIP，靠 Host / Nginx 分流。  
- **静态**另用 CDN LB IP。  
- 仅当故意要「不同域名不同入口 IP」时，再给同一 tip 加多条 Forwarding Rule；默认不必。

下一步：[05-dns-nginx-domains.md](05-dns-nginx-domains.md)
