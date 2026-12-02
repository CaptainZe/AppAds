# 01 · 云基础：Project / 网络 / VM

## 1. Project

| 项 | 现网 |
|----|------|
| Project ID | `anlan-tech-77` |
| 显示名 | Anlan Tech |

```bash
gcloud config set project anlan-tech-77

# 现网实际用到的即可；托管证书走 Compute SSL，一般不必开 Certificate Manager
gcloud services enable \
  compute.googleapis.com \
  storage.googleapis.com
```

APIs 控制台里 Logging/Monitoring 若出现高错误率，多为 VM access scope 过窄导致 Agent 403，**不影响**业务 HTTP；需要机内写日志时再扩 scope / IAM。

## 2. 防火墙（最小集）

| 规则 | 源 | 端口 | 用途 |
|------|-----|------|------|
| SSH 白名单 | 你家公网 IP/32 | 22 | 有公网 IP 时 |
| LB → VM | `130.211.0.0/22`, `35.191.0.0/16` | 80 | HTTPS LB 健康检查与转发 |

**不要**对公网开放 `3306` / `6379` / `9200` / `8080` / `8082` / `8083`。  
业务只经 LB → VM:**80**（Nginx）。

## 3. VM

| 项 | 现网 |
|----|------|
| 名称 | `appads-prod-1` |
| Zone | `us-west1-a` |
| 规格 | **2 vCPU + 16GB**（如 `e2-highmem-2`） |
| OS | Rocky Linux 9 |
| 数据盘 | ~300G SSD → `/data` |
| 用户 | SSH：`anlan77team`；服务用户：`www` |

### 3.1 挂载 `/data`

```bash
lsblk -o NAME,SIZE,FSTYPE,MOUNTPOINT
# 空盘示例（设备名以实机为准）
sudo mkfs.xfs -f /dev/sdb
sudo mkdir -p /data
sudo mount /dev/sdb /data
UUID=$(sudo blkid -s UUID -o value /dev/sdb)
echo "UUID=${UUID} /data xfs defaults,nofail 0 2" | sudo tee -a /etc/fstab
sudo mount -a
df -h /data
```

### 3.2 目录与用户

```bash
sudo mkdir -p /data/{local,www,logs,mysql,redis,es}
sudo mkdir -p /data/logs/{ads-admin,ads-api,ads-push}
id www 2>/dev/null || sudo useradd -r -s /sbin/nologin www
sudo chown -R www:www /data/www /data/logs
```

布局：

```text
/data/local     JDK21 等
/data/www       ads-admin / ads-api / ads-push
/data/logs      应用日志
/data/mysql|redis|es
```

### 3.3 SSH

```bash
gcloud compute ssh anlan77team@appads-prod-1 --project=anlan-tech-77 --zone=us-west1-a
```

有公网 IP 时也可用 OpenSSH；密钥由 `gcloud` 写入项目元数据。

下一步：[02-middleware.md](02-middleware.md)
