-- AppAds business: push notice (v1)
-- Run AFTER 01-project-init ddl + dml（库名以 intake 为准，如 video_downloader_bak）
-- 对齐 app-vd 裁剪：HOT/EDGING/RECALL；含 biz_notice_video（无 language / 无统计）
-- 无 scene / filter_vip / user_queue_scene；一包一条 biz_notice_user_conf

SET NAMES utf8mb4;

-- ----------------------------
-- biz_notice_conf
-- ----------------------------
DROP TABLE IF EXISTS `notice_conf`;
DROP TABLE IF EXISTS `biz_notice_conf`;
CREATE TABLE `biz_notice_conf` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `package_id` varchar(32) NOT NULL COMMENT '归属包',
  `min_version` bigint(20) NOT NULL DEFAULT '0' COMMENT '最小版本号，0不限',
  `max_version` bigint(20) NOT NULL DEFAULT '0' COMMENT '最高版本号，0不限',
  `trigger_time` int(11) NOT NULL DEFAULT '0' COMMENT '当前小时内秒偏移0-3599；admin按槽位0-5落库为[slot*600,(slot+1)*600)随机秒',
  `status` tinyint(2) NOT NULL DEFAULT '1' COMMENT '状态：1启用 0停用',
  `send_interval` int(11) NOT NULL DEFAULT '1' COMMENT '发送间隔（毫秒）',
  `push_data_type` int(11) NOT NULL DEFAULT '1' COMMENT '推送数据类型：1热门视频/2擦边视频/3召回推送',
  `notice_type` tinyint(4) DEFAULT '0' COMMENT '推送方式：0通知 1透传（写入 PushMessage.data.notice_type）',
  `assign_hours` varchar(255) NOT NULL DEFAULT '' COMMENT '指定小时列表（可选，|分隔）',
  `begin_hour` int(10) NOT NULL DEFAULT '0' COMMENT '开始小时',
  `end_hour` int(10) NOT NULL DEFAULT '0' COMMENT '结束小时',
  `update_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '更新时间（毫秒时间戳）',
  `create_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '创建时间（毫秒时间戳）',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_package_id` (`package_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推送任务配置';

-- ----------------------------
-- biz_notice_content
-- ----------------------------
DROP TABLE IF EXISTS `notice_content`;
DROP TABLE IF EXISTS `biz_notice_content`;
CREATE TABLE `biz_notice_content` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `package_id` varchar(32) NOT NULL COMMENT '归属包',
  `type` int(11) NOT NULL DEFAULT '1' COMMENT '类型：1热门视频/2擦边视频/3召回推送（对齐 PushDataType）',
  `title` longtext COMMENT '标题（多语言JSON）',
  `body` longtext COMMENT '内容（多语言JSON）',
  `image` varchar(1000) NOT NULL DEFAULT '' COMMENT '图片URL（召回推送用作封面）',
  `status` tinyint(2) NOT NULL DEFAULT '0' COMMENT '状态：1启用 0停用',
  `update_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '更新时间（毫秒时间戳）',
  `create_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '创建时间（毫秒时间戳）',
  PRIMARY KEY (`id`),
  KEY `idx_package_type_status` (`package_id`, `type`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推送内容配置';

-- ----------------------------
-- biz_notice_video（对标 vd_push_video_pool；无 language / 无统计）
-- ----------------------------
DROP TABLE IF EXISTS `biz_notice_video`;
CREATE TABLE `biz_notice_video` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `package_id` varchar(32) NOT NULL COMMENT '归属包',
  `type` int(11) NOT NULL DEFAULT '1' COMMENT '类型：1热门/2擦边/3召回（对齐 PushDataType；召回业务可不配视频）',
  `image_url` varchar(1000) NOT NULL DEFAULT '' COMMENT '视频封面',
  `org_image_url` varchar(1000) NOT NULL DEFAULT '' COMMENT '视频封面原图',
  `url` varchar(1000) NOT NULL DEFAULT '' COMMENT '视频地址',
  `order_num` int(11) NOT NULL DEFAULT '0' COMMENT '排序号',
  `status` tinyint(2) NOT NULL DEFAULT '0' COMMENT '状态：1启用 0停用',
  `update_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '更新时间（毫秒时间戳）',
  `create_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '创建时间（毫秒时间戳）',
  PRIMARY KEY (`id`),
  KEY `idx_package_type_status` (`package_id`, `type`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推送视频池';

-- ----------------------------
-- biz_notice_user_conf（每包一条；无 scene / VIP）
-- ----------------------------
DROP TABLE IF EXISTS `notice_user_conf`;
DROP TABLE IF EXISTS `biz_notice_user_conf`;
CREATE TABLE `biz_notice_user_conf` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `package_id` varchar(32) NOT NULL COMMENT '归属包（一包一条）',
  `min_version` bigint(20) NOT NULL DEFAULT '0' COMMENT '最小版本号，0不限',
  `active_days` int(11) NOT NULL DEFAULT '0' COMMENT '最大活跃天数（相对 biz_user.last_time），0不限',
  `status` tinyint(2) NOT NULL DEFAULT '0' COMMENT '状态：1启用 0停用',
  `update_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '更新时间（毫秒时间戳）',
  `create_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '创建时间（毫秒时间戳）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_package_id` (`package_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推送用户队列配置';

-- ----------------------------
-- 字典：推送下拉（admin useDict；业务代码仍可用 Java 枚举）
-- dict_type id 50+ / dict_data id 500+，避开脚手架种子
-- ----------------------------
INSERT INTO `sys_dict_type` VALUES (50, '推送方式', 'push_notice_type', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '0通知/1透传')
ON DUPLICATE KEY UPDATE `dict_name` = VALUES(`dict_name`), `remark` = VALUES(`remark`);
INSERT INTO `sys_dict_type` VALUES (52, '推送启用状态', 'notice_enable_status', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '1启用/0停用')
ON DUPLICATE KEY UPDATE `dict_name` = VALUES(`dict_name`), `remark` = VALUES(`remark`);
INSERT INTO `sys_dict_type` VALUES (54, '推送数据类型', 'push_data_type', 103, 1, '2026-11-26 00:00:00', NULL, NULL, '1热门视频/2擦边视频/3召回推送')
ON DUPLICATE KEY UPDATE `dict_name` = VALUES(`dict_name`), `remark` = VALUES(`remark`);
INSERT INTO `sys_dict_type` VALUES (58, '推送触发时间槽', 'notice_trigger_time_slot', 103, 1, '2026-11-17 00:00:00', NULL, NULL, '0~5；每档约10分钟；落库为[slot*600,(slot+1)*600)随机秒')
ON DUPLICATE KEY UPDATE `dict_name` = VALUES(`dict_name`), `remark` = VALUES(`remark`);

INSERT INTO `sys_dict_data` VALUES (500, 1, '通知', '0', 'push_notice_type', '', 'primary', 'Y', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `dict_label` = VALUES(`dict_label`), `dict_value` = VALUES(`dict_value`);
INSERT INTO `sys_dict_data` VALUES (501, 2, '透传', '1', 'push_notice_type', '', 'success', 'N', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `dict_label` = VALUES(`dict_label`), `dict_value` = VALUES(`dict_value`);

INSERT INTO `sys_dict_data` VALUES (510, 1, '启用', '1', 'notice_enable_status', '', 'success', 'Y', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `dict_label` = VALUES(`dict_label`), `dict_value` = VALUES(`dict_value`);
INSERT INTO `sys_dict_data` VALUES (511, 2, '停用', '0', 'notice_enable_status', '', 'info', 'N', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `dict_label` = VALUES(`dict_label`), `dict_value` = VALUES(`dict_value`);

INSERT INTO `sys_dict_data` VALUES (520, 1, '热门视频', '1', 'push_data_type', '', 'primary', 'Y', 103, 1, '2026-11-26 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `dict_label` = VALUES(`dict_label`), `dict_value` = VALUES(`dict_value`);
INSERT INTO `sys_dict_data` VALUES (521, 2, '擦边视频', '2', 'push_data_type', '', 'success', 'N', 103, 1, '2026-11-26 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `dict_label` = VALUES(`dict_label`), `dict_value` = VALUES(`dict_value`);
INSERT INTO `sys_dict_data` VALUES (522, 3, '召回推送', '3', 'push_data_type', '', 'warning', 'N', 103, 1, '2026-11-26 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `dict_label` = VALUES(`dict_label`), `dict_value` = VALUES(`dict_value`), `list_class` = VALUES(`list_class`);

INSERT INTO `sys_dict_data` VALUES (540, 1, '00:00~09:59', '0', 'notice_trigger_time_slot', '', 'primary', 'Y', 103, 1, '2026-11-17 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `dict_label` = VALUES(`dict_label`), `dict_value` = VALUES(`dict_value`);
INSERT INTO `sys_dict_data` VALUES (541, 2, '10:00~19:59', '1', 'notice_trigger_time_slot', '', 'success', 'N', 103, 1, '2026-11-17 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `dict_label` = VALUES(`dict_label`), `dict_value` = VALUES(`dict_value`);
INSERT INTO `sys_dict_data` VALUES (542, 3, '20:00~29:59', '2', 'notice_trigger_time_slot', '', 'info', 'N', 103, 1, '2026-11-17 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `dict_label` = VALUES(`dict_label`), `dict_value` = VALUES(`dict_value`);
INSERT INTO `sys_dict_data` VALUES (543, 4, '30:00~39:59', '3', 'notice_trigger_time_slot', '', 'warning', 'N', 103, 1, '2026-11-17 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `dict_label` = VALUES(`dict_label`), `dict_value` = VALUES(`dict_value`);
INSERT INTO `sys_dict_data` VALUES (544, 5, '40:00~49:59', '4', 'notice_trigger_time_slot', '', 'danger', 'N', 103, 1, '2026-11-17 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `dict_label` = VALUES(`dict_label`), `dict_value` = VALUES(`dict_value`);
INSERT INTO `sys_dict_data` VALUES (545, 6, '50:00~59:59', '5', 'notice_trigger_time_slot', '', 'info', 'N', 103, 1, '2026-11-17 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `dict_label` = VALUES(`dict_label`), `dict_value` = VALUES(`dict_value`);

-- ----------------------------
-- 菜单：推送管理（2300 段）
-- ----------------------------
INSERT INTO `sys_menu` VALUES (2300, '推送管理', 0, 6, 'push', NULL, NULL, 1, 0, 'M', '0', '0', NULL, 'message', 103, 1, '2026-11-13 00:00:00', NULL, NULL, 'business/push')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `path` = VALUES(`path`), `remark` = VALUES(`remark`);

-- 推送任务 noticeConf
INSERT INTO `sys_menu` VALUES (2310, '推送任务', 2300, 1, 'noticeConf', 'business/push/noticeConf/index', NULL, 1, 0, 'C', '0', '0', 'business:noticeConf:list', '#', 103, 1, '2026-11-13 00:00:00', NULL, NULL, 'biz_notice_conf')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `component` = VALUES(`component`), `perms` = VALUES(`perms`), `remark` = VALUES(`remark`);
INSERT INTO `sys_menu` VALUES (2311, '推送任务查询', 2310, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:noticeConf:query', '#', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2312, '推送任务新增', 2310, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:noticeConf:add', '#', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2313, '推送任务修改', 2310, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:noticeConf:edit', '#', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2314, '推送任务删除', 2310, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:noticeConf:remove', '#', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);

-- 推送文案 noticeContent
INSERT INTO `sys_menu` VALUES (2320, '推送文案', 2300, 2, 'noticeContent', 'business/push/noticeContent/index', NULL, 1, 0, 'C', '0', '0', 'business:noticeContent:list', '#', 103, 1, '2026-11-13 00:00:00', NULL, NULL, 'biz_notice_content')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `component` = VALUES(`component`), `perms` = VALUES(`perms`), `remark` = VALUES(`remark`);
INSERT INTO `sys_menu` VALUES (2321, '推送文案查询', 2320, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:noticeContent:query', '#', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2322, '推送文案新增', 2320, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:noticeContent:add', '#', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2323, '推送文案修改', 2320, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:noticeContent:edit', '#', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2324, '推送文案删除', 2320, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:noticeContent:remove', '#', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2325, '推送文案导出', 2320, 5, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:noticeContent:export', '#', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2326, '推送文案导入', 2320, 6, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:noticeContent:import', '#', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);

-- 用户队列配置 noticeUserConf
INSERT INTO `sys_menu` VALUES (2330, '用户队列配置', 2300, 3, 'noticeUserConf', 'business/push/noticeUserConf/index', NULL, 1, 0, 'C', '0', '0', 'business:noticeUserConf:list', '#', 103, 1, '2026-11-13 00:00:00', NULL, NULL, 'biz_notice_user_conf')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `component` = VALUES(`component`), `perms` = VALUES(`perms`), `remark` = VALUES(`remark`);
INSERT INTO `sys_menu` VALUES (2331, '用户队列配置查询', 2330, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:noticeUserConf:query', '#', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2332, '用户队列配置新增', 2330, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:noticeUserConf:add', '#', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2333, '用户队列配置修改', 2330, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:noticeUserConf:edit', '#', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2334, '用户队列配置删除', 2330, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:noticeUserConf:remove', '#', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);

-- 推送工具（QA）
INSERT INTO `sys_menu` VALUES (2340, '推送工具', 2300, 4, 'pushTool', 'business/push/pushTool/index', NULL, 1, 0, 'C', '0', '0', 'business:pushTool:list', '#', 103, 1, '2026-11-13 00:00:00', NULL, NULL, 'QA推送工具')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `component` = VALUES(`component`), `perms` = VALUES(`perms`), `remark` = VALUES(`remark`);
INSERT INTO `sys_menu` VALUES (2341, '推送工具执行', 2340, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:pushTool:exec', '#', 103, 1, '2026-11-13 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `perms` = VALUES(`perms`);

-- 推送视频 noticeVideo（2360 段；避开 ads 2350、业务配置 2400）
INSERT INTO `sys_menu` VALUES (2360, '推送视频', 2300, 5, 'noticeVideo', 'business/push/noticeVideo/index', NULL, 1, 0, 'C', '0', '0', 'business:noticeVideo:list', '#', 103, 1, '2026-11-26 00:00:00', NULL, NULL, 'biz_notice_video')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `component` = VALUES(`component`), `perms` = VALUES(`perms`), `remark` = VALUES(`remark`);
INSERT INTO `sys_menu` VALUES (2361, '推送视频查询', 2360, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:noticeVideo:query', '#', 103, 1, '2026-11-26 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2362, '推送视频新增', 2360, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:noticeVideo:add', '#', 103, 1, '2026-11-26 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2363, '推送视频修改', 2360, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:noticeVideo:edit', '#', 103, 1, '2026-11-26 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2364, '推送视频删除', 2360, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:noticeVideo:remove', '#', 103, 1, '2026-11-26 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
