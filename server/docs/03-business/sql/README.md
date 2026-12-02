# 业务 SQL

增量脚本：在脚手架库（`01-project-init/sql` 已导入）之上执行。

| 文件 | 说明 |
|------|------|
| [v1-notice.sql](v1-notice.sql) | 业务推送：`biz_notice_conf` / `content` / `video` / `user_conf` + 字典（热门/擦边/召回）+ 菜单 |
| [v1-ads-user-control.sql](v1-ads-user-control.sql) | 广告用户控制：`biz_ads_user_control` + 字典 `biz_enable_status` +「用户数据」菜单 |
| [v1-biz-config.sql](v1-biz-config.sql) | 业务配置：`biz_shortcut_bookmark` / `biz_domain_blacklist` + 一级菜单 2400 |
| [v1-toolbox.sql](v1-toolbox.sql) | 工具箱菜单（VD 迁移 / 封面转存）+ 推送视频导入导出按钮 |

导入示例：

```sql
USE video_downloader_bak;
SOURCE .../03-business/sql/v1-notice.sql;
SOURCE .../03-business/sql/v1-ads-user-control.sql;
SOURCE .../03-business/sql/v1-biz-config.sql;
SOURCE .../03-business/sql/v1-toolbox.sql;
```

可重复执行：表用 `DROP IF EXISTS`；菜单用固定 `menu_id`，执行前请确认无冲突，或改为手工合并。
