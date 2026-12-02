# 05 · DNS / Nginx / 域名

域名注册在 **百度云**；业务在 GCP `anlan-tech-77`。

## 1. 百度云 A 记录（现网）

| 主机记录 | 类型 | 记录值 | 用途 |
|----------|------|--------|------|
| `admin` | A | `136.110.134.127` | https://admin.anlan.ink |
| `api` | A | `136.110.134.127` | https://api.anlan.ink |
| `static` | A | `8.233.122.176` | https://static.anlan.ink |

HTTP 同主机名由 LB **301** 到 HTTPS。

## 2. Nginx（`/etc/nginx/conf.d/ads.conf`）

| `server_name` | 行为 |
|---------------|------|
| `admin.anlan.ink` | 静态 `/usr/share/nginx/html/ads`；`/prod-api/` → `127.0.0.1:8083` |
| `api.anlan.ink` | `/` → `127.0.0.1:8080` |

TLS 在 LB；机上只听 80。

### 下划线 Header

调试头 `sign_pass` / `test_user_id` 含下划线。在 **`http` 块**开启：

```nginx
underscores_in_headers on;
```

```bash
sudo nginx -t && sudo systemctl reload nginx
sudo nginx -T 2>/dev/null | grep underscores_in_headers
```

未开启时 Nginx 会丢弃该头，后端仍走验签。

## 3. admin-ui

本机 `npm run build` 后，将 `dist` 同步到 VM 静态目录（如 `/usr/share/nginx/html/ads`），保证生产 `VITE` 基路径与 `/prod-api/` 一致。

## 4. 冒烟

```bash
curl -I https://admin.anlan.ink/
curl -I https://api.anlan.ink/
curl -I https://static.anlan.ink/
```

证书：

```bash
gcloud compute ssl-certificates describe cert-appads-biz --global \
  --format="yaml(managed.status,managed.domainStatus)"
gcloud compute ssl-certificates describe cert-appads-static --global \
  --format="yaml(managed.status,managed.domainStatus)"
```

下一步：[06-ops.md](06-ops.md)
