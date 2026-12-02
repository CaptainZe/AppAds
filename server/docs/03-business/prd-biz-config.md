# PRD · 业务配置（快捷书签 / 域名黑名单）+ 客户端相关接口

> 对齐 app-vd：`shortcutBookmark` / `videoBlackList` / 用户搜索历史与用户书签 / PushData 拉素材。  
> 仅一套 `/api/...`；表名 `biz_*`。

---

## 1. 裁剪相对 VD

| 项 | VD | AppAds |
|----|-----|--------|
| 系统书签表 | `vd_shortcut_bookmark`（含 country） | **`biz_shortcut_bookmark`，无 country**；按 `package_id` |
| 域名表 | `vd_domain_white_list_config`（含 type） | **`biz_domain_blacklist`，无 type**；专供视频黑名单 |
| API 版本 | 多套 V1/V6 | **仅 `/api/...`** |
| 配置缓存 | 内存 flush | **Redis**；admin 写后删 key |

---

## 2. 表

### `biz_shortcut_bookmark`

`package_id, name, icon_url, url, description, order_num, status, create/update_time`

### `biz_domain_blacklist`

`domain, name, create/update_time`

SQL：[`sql/v1-biz-config.sql`](sql/v1-biz-config.sql)

---

## 3. API

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/sys/shortcutBookmark/get` | 启用书签，按包；icon 做 GCS 域名替换 |
| POST | `/api/sys/videoBlackList/get` | 域名黑名单列表 |
| POST | `/api/user/userSearchHistory/report\|get` | Redis zset；上限 10 条快照；TTL 30 天 |
| POST | `/api/user/userShortcutBookmark/report\|get` | Redis zset；上限 10；TTL 90 天 |
| POST | `/api/push/edgingVideo`、`/hotVideo` | 文案+视频随机；无 language；可选结果缓存 1h |

Header 取自 `LoginApiHelper`（与现有 ads/sys 一致）。

---

## 4. Redis

| Key | 用途 |
|-----|------|
| `shortcut_bookmark_map` | packageId → 启用书签 List |
| `domain_blacklist_list` | 黑名单 List |
| `user_search_history_%s` | userId；zset |
| `user_shortcut_bookmark_%s` | userId；zset |
| `push_edging_video_data_%s_%s_%s` | packageId, appLang, scene |
| `push_hot_video_data_%s_%s_%s` | 同上 |

---

## 5. 管理端

一级菜单 **业务配置**（`menu_id=2400`）：

- 快捷书签 → `business/bizConfig/shortcutBookmark/index`
- 域名黑名单 → `business/bizConfig/domainBlacklist/index`

写后失效对应 Redis key。

---

## 6. 检查清单

- [x] 无 country / 无 domain type  
- [x] 仅一套 `/api`  
- [x] 书签/黑名单 Redis；用户历史 Redis  
- [x] PushData 用已有 `biz_notice_content` / `biz_notice_video`  
