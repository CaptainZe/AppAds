# 03 · 三服务（ads-admin / ads-api / ads-push）

个人机精简部署：**无** `urlprobe`、**无** JMX Prometheus agent。

## 约定

| 服务 | 目录 | 端口 | 堆 | 运行 jar |
|------|------|------|-----|----------|
| ads-admin | `/data/www/ads-admin` | **8083** | 512m | `ads-admin.jar` |
| ads-api | `/data/www/ads-api` | **8080** | 1g | `ads-api.jar` |
| ads-push | `/data/www/ads-push` | **8082** | 1g | `ads-push.jar` |

```bash
sudo mkdir -p /data/www/ads-admin/{conf,tmp}
sudo mkdir -p /data/www/ads-api/{conf,tmp}
sudo mkdir -p /data/www/ads-push/{conf,tmp}
sudo mkdir -p /data/logs/{ads-admin,ads-api,ads-push}
sudo chown -R www:www /data/www /data/logs
```

## conf

从仓库 `server/igg-*/src/main/resources/` 拷到机上并改 **prod**：

| 仓库 | 机上 |
|------|------|
| `application.yml` | `/data/www/<svc>/conf/application.yml` |
| `application-prod.yml` | `/data/www/<svc>/conf/application-prod.yml` |
| `logback-plus.xml` | `/data/www/<svc>/conf/logback.xml`（改日志目录） |

`application-prod.yml` 要点：

- MySQL → `127.0.0.1` / 库 `app_ads` / `useSSL=false` / `serverTimezone=UTC`
- Redis → `127.0.0.1`
- ES → `127.0.0.1:9200`（admin/api）
- GCS：`default-bucket` / `private-bucket` → `anlan-appads-gcs`（或你们 private 桶名）
- `agent-domain` / `private-agent-domain` → `https://static.anlan.ink`
- `-Denv=prod`；时区 JVM：`GMT+0`（与机 UTC 一致）

## env.txt 示例（admin）

路径：`/data/www/ads-admin/env.txt`

```bash
JAVA_BIN="/data/local/jdk21/bin/java"

JAVA_OPTS="-server \
-Xms512m -Xmx512m \
-XX:MetaspaceSize=256m \
-XX:MaxMetaspaceSize=256m \
-XX:+DisableExplicitGC \
-Xverify:none \
-XX:+HeapDumpOnOutOfMemoryError \
-XX:ErrorFile=/data/logs/ads-admin/java-error.log \
-XX:HeapDumpPath=/data/logs/ads-admin/dump.log \
-Dserver.name=ads-admin \
-Denv=prod \
-Djava.net.preferIPv4Stack=true \
-Djava.security.egd=file:/dev/./urandom \
-Dfile.encoding=UTF-8 \
-Duser.timezone=GMT+0 \
-Djava.io.tmpdir=/data/www/ads-admin/tmp"

SPRING_OPTS="--spring.profiles.active=prod --spring.config.location=/data/www/ads-admin/conf/application.yml,/data/www/ads-admin/conf/application-prod.yml --logging.config=/data/www/ads-admin/conf/logback.xml"

SHUTDOWN_URL=""
SLEEP_TIME=10
```

api / push：改目录名、堆（1g）、`server.name`、日志路径；端口由 yml 的 `server.port` 决定。

## systemd

unit 名：`ads-admin` / `ads-api` / `ads-push`（`enabled`）。  
`ExecStart` 使用上述 `JAVA_BIN` + jar 名 `ads-*.jar`（以 `systemctl cat` 为准）。

```bash
sudo systemctl daemon-reload
sudo systemctl enable --now ads-admin ads-api
# push 按需
sudo systemctl status ads-admin ads-api --no-pager
```

## 构建与上传 jar

本机：

```powershell
cd D:\Ace\Develop\MyWork\AppAds\server
mvn -pl igg-admin,igg-api -am clean package -DskipTests

gcloud compute scp "D:\Ace\Develop\MyWork\AppAds\server\igg-admin\target\igg-admin-1.0.0-RELEASE.jar" anlan77team@appads-prod-1:/tmp/igg-admin-1.0.0-RELEASE.jar --project=anlan-tech-77 --zone=us-west1-a
gcloud compute scp "D:\Ace\Develop\MyWork\AppAds\server\igg-api\target\igg-api-1.0.0-RELEASE.jar" anlan77team@appads-prod-1:/tmp/igg-api-1.0.0-RELEASE.jar --project=anlan-tech-77 --zone=us-west1-a
```

PowerShell **不要**把 `` ` `` 粘成一行字面量；用单行命令。

机上：

```bash
sudo systemctl stop ads-admin ads-api
sudo cp /tmp/igg-admin-1.0.0-RELEASE.jar /data/www/ads-admin/ads-admin.jar
sudo cp /tmp/igg-api-1.0.0-RELEASE.jar   /data/www/ads-api/ads-api.jar
sudo chown www:www /data/www/ads-admin/ads-admin.jar /data/www/ads-api/ads-api.jar
sudo systemctl start ads-admin ads-api
sudo journalctl -u ads-admin -u ads-api --since "1 min ago" --no-pager \
  | grep -iE 'Started AdminApplication|Started ApiApplication|oss client create'
```

admin-ui：本机构建 `dist` 后同步到 Nginx 静态目录（见 [05](05-dns-nginx-domains.md)）。

下一步：[04-gcs-cdn-lb.md](04-gcs-cdn-lb.md)
