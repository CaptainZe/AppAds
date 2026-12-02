# 06 · 运维与常见坑

## 1. 发版（jar）

见 [03-services.md](03-services.md)「构建与上传」。改了 `igg-common-oss` 等公共模块时务必 **`clean package`**，再 scp，避免旧依赖打进 fat jar。

```bash
sudo journalctl -u ads-admin -u ads-api -n 80 --no-pager \
  | grep -iE 'Started AdminApplication|Started ApiApplication|oss client|ERROR'
```

## 2. OSS / 上传

| 现象 | 处理 |
|------|------|
| `oss client cert not find` | 录入 `biz_cert`：`oss_config_key` 后重启 |
| `Cannot insert legacy ACL` + UBLA | 确认运行包已去掉 `setAcl`；组织策略下**不能**改 Fine-grained |
| `Field 'url' doesn't have a default value` | 上传返回 null（多半仍是 ACL/权限失败）；先看 `upload error` 日志 |
| 上传成功 | URL 形如 `https://static.anlan.ink/<path>` |

## 3. 客户端 API 验签

- 算法与 ServerKey 见 [app-api.md](../../04-api/app-api.md)  
- 包名须在 `biz_package_config` 且含 `server_key`  
- 调试：Header `sign_pass: 1`（需 Nginx `underscores_in_headers on`）  
- `init` 不需要 token；其它业务接口需要

## 4. 日志位置

| | |
|--|--|
| journald | `sudo journalctl -u ads-admin -u ads-api -f` |
| 文件 | `/data/logs/ads-admin/` · `/data/logs/ads-api/`（以 logback 为准） |

## 5. 安全习惯

- 改掉管理端默认密码  
- `appads-gcs-key.json` 等 SA 密钥勿提交 Git；用完可删本地副本  
- SSH 限源 IP；库端口不对公网  
- 组织策略：密钥创建 / UBLA 等按需保持收紧  

## 6. 费用与空闲

LB + 2C16G + SSD + CDN 出网是主要成本；长期不用可考虑停 VM（LB 仍可能计费）。

## 相关

- 推送导入 / VD 工具箱：[prd-push-import.md](../../03-business/prd-push-import.md)  
- 推送业务说明：[prd-push.md](../../03-business/prd-push.md)  
