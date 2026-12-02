# 02 · 中间件（单机 2C16G）

安装顺序：JDK21 → Nginx → MySQL → Redis → ES。全部只听本机或按需绑定；**不对公网**开放库端口。

## 内存粗分

| 组件 | 建议 |
|------|------|
| OS + cache | 2～3G |
| MySQL | 1～2G |
| Redis | 256～512M |
| ES | **1～2G（严控）** |
| ads-admin | 512m |
| ads-api / ads-push | 各 1g |

OOM 时优先再砍 ES。

## JDK 21

安装到 `/data/local/jdk21`，三服务 `JAVA_BIN` 指向：

```text
/data/local/jdk21/bin/java
```

## MySQL

| 项 | 现网约定 |
|----|----------|
| 库名 | `app_ads` |
| 业务用户 | 如 `biz`（密码自管，勿提交 Git） |
| 绑定 | 建议 `127.0.0.1`；勿对公网开 3306 |
| 时区 | 与机一致 **UTC**；JDBC `serverTimezone=UTC` |

先导脚手架 DDL/DML（[01-project-init/sql](../../01-project-init/sql/README.md)），再导业务增量（[03-business/sql](../../03-business/sql/README.md)）。

## Redis

- 绑定 `127.0.0.1`
- key-prefix：`ads_`（与产品前缀一致）
- 个人机可无密码；`application-prod.yml` 对应留空字符串

## Elasticsearch

- 单节点；堆 1～2g
- `easy-es.address`：`127.0.0.1:9200`（admin/api）；安全可关，用户名密码空
- push 侧若 `easy-es.enable: false` 可不动

## Nginx（骨架）

- listen **80**（TLS 在 GCP HTTPS LB 终结）
- 站点配置见 [05-dns-nginx-domains.md](05-dns-nginx-domains.md)（`ads.conf`）
- admin-ui 静态目录示例：`/usr/share/nginx/html/ads`

```bash
sudo nginx -t && sudo systemctl reload nginx
```

下一步：[03-services.md](03-services.md)
