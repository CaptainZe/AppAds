-- AppAds business: shortcut bookmark + domain blacklist (v1)
-- Run AFTER 01-project-init ddl + dml
-- Menus: 一级「业务配置」2400；避开 push 2300/2360、ads 2350

SET NAMES utf8mb4;

-- ----------------------------
-- biz_shortcut_bookmark（对标 vd_shortcut_bookmark；无 country）
-- ----------------------------
DROP TABLE IF EXISTS `biz_shortcut_bookmark`;
CREATE TABLE `biz_shortcut_bookmark` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `package_id` varchar(32) NOT NULL COMMENT '归属包',
  `name` varchar(255) NOT NULL DEFAULT '' COMMENT '书签名称',
  `icon_url` varchar(1000) NOT NULL DEFAULT '' COMMENT '书签icon',
  `url` varchar(1000) NOT NULL DEFAULT '' COMMENT '书签地址',
  `description` varchar(1000) NOT NULL DEFAULT '' COMMENT '书签描述',
  `order_num` int(11) NOT NULL DEFAULT '0' COMMENT '排序号',
  `status` tinyint(2) NOT NULL DEFAULT '0' COMMENT '状态：1启用 0停用',
  `update_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '更新时间（毫秒时间戳）',
  `create_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '创建时间（毫秒时间戳）',
  PRIMARY KEY (`id`),
  KEY `idx_package_status` (`package_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统快捷书签';

-- ----------------------------
-- biz_domain_blacklist（对标 vd_domain_white_list_config 视频黑名单；无 type）
-- ----------------------------
DROP TABLE IF EXISTS `biz_domain_blacklist`;
CREATE TABLE `biz_domain_blacklist` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `domain` varchar(255) NOT NULL DEFAULT '' COMMENT '域名',
  `name` varchar(255) NOT NULL DEFAULT '' COMMENT '域名名称',
  `update_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '更新时间（毫秒时间戳）',
  `create_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '创建时间（毫秒时间戳）',
  PRIMARY KEY (`id`),
  KEY `idx_domain` (`domain`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='视频下载域名黑名单';

-- ----------------------------
-- 菜单：业务配置（2400 段）
-- ----------------------------
INSERT INTO `sys_menu` VALUES (2400, '业务配置', 0, 7, 'bizConfig', NULL, NULL, 1, 0, 'M', '0', '0', NULL, 'tree-table', 103, 1, '2026-11-26 00:00:00', NULL, NULL, 'business/bizConfig')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `path` = VALUES(`path`), `remark` = VALUES(`remark`);

INSERT INTO `sys_menu` VALUES (2410, '快捷书签', 2400, 1, 'shortcutBookmark', 'business/bizConfig/shortcutBookmark/index', NULL, 1, 0, 'C', '0', '0', 'business:shortcutBookmark:list', '#', 103, 1, '2026-11-26 00:00:00', NULL, NULL, 'biz_shortcut_bookmark')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `component` = VALUES(`component`), `perms` = VALUES(`perms`), `remark` = VALUES(`remark`);
INSERT INTO `sys_menu` VALUES (2411, '快捷书签查询', 2410, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:shortcutBookmark:query', '#', 103, 1, '2026-11-26 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2412, '快捷书签新增', 2410, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:shortcutBookmark:add', '#', 103, 1, '2026-11-26 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2413, '快捷书签修改', 2410, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:shortcutBookmark:edit', '#', 103, 1, '2026-11-26 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2414, '快捷书签删除', 2410, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:shortcutBookmark:remove', '#', 103, 1, '2026-11-26 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);

INSERT INTO `sys_menu` VALUES (2420, '域名黑名单', 2400, 2, 'domainBlacklist', 'business/bizConfig/domainBlacklist/index', NULL, 1, 0, 'C', '0', '0', 'business:domainBlacklist:list', '#', 103, 1, '2026-11-26 00:00:00', NULL, NULL, 'biz_domain_blacklist')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `component` = VALUES(`component`), `perms` = VALUES(`perms`), `remark` = VALUES(`remark`);
INSERT INTO `sys_menu` VALUES (2421, '域名黑名单查询', 2420, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:domainBlacklist:query', '#', 103, 1, '2026-11-26 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2422, '域名黑名单新增', 2420, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:domainBlacklist:add', '#', 103, 1, '2026-11-26 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2423, '域名黑名单修改', 2420, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:domainBlacklist:edit', '#', 103, 1, '2026-11-26 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2424, '域名黑名单删除', 2420, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:domainBlacklist:remove', '#', 103, 1, '2026-11-26 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
