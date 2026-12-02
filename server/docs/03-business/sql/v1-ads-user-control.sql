-- ClapFinder business: ads user control / anti-audit mark (v1)
-- Run AFTER 01-project-init ddl + dml on clap_finder
-- See prd-ads.md: one row per package (no ALL); threshold only for package+version Redis set
-- Menu under 用户数据 (2200); ids 2350+ avoid push 2300–2341

SET NAMES utf8mb4;

-- ----------------------------
-- biz_ads_user_control
-- ----------------------------
DROP TABLE IF EXISTS `biz_deep_link_control`;
DROP TABLE IF EXISTS `biz_ads_user_control`;
CREATE TABLE `biz_ads_user_control` (
  `id` bigint(20) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `package_id` varchar(32) NOT NULL COMMENT '归属包（一包一条；不支持ALL）',
  `threshold` int(11) NOT NULL DEFAULT '20' COMMENT '包+版本非广告标记集合人数上限；整包集合不限',
  `test_user_ids` varchar(2000) NOT NULL DEFAULT '' COMMENT '白名单userId，|分隔；名单内不受非广告强制',
  `force_user_ids` varchar(2000) NOT NULL DEFAULT '' COMMENT '测试后门userId，|分隔；命中则直接返回force_user_type',
  `force_user_type` tinyint(2) NOT NULL DEFAULT '0' COMMENT '后门返回用户类型：0自然 1广告',
  `dp_force_device_ids` varchar(2000) NOT NULL DEFAULT '' COMMENT '测试设备id，换行分隔；命中则init返回dpForce=1',
  `status` tinyint(2) NOT NULL DEFAULT '1' COMMENT '状态：1启用 0停用',
  `update_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '更新时间（毫秒时间戳）',
  `create_time` bigint(20) NOT NULL DEFAULT '0' COMMENT '创建时间（毫秒时间戳）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_package_id` (`package_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='广告用户判定控制（按包；防审核标记配置）';

-- ----------------------------
-- 字典：通用启用状态（对齐 EnableStatusEnum；admin useDict）
-- dict_type id 56 / dict_data id 530+，避开脚手架 ≤48 与推送 50–54 / 500–520
-- ----------------------------
INSERT INTO `sys_dict_type` VALUES (56, '启用状态', 'biz_enable_status', 103, 1, '2026-11-16 00:00:00', NULL, NULL, '1启用/0停用')
ON DUPLICATE KEY UPDATE `dict_name` = VALUES(`dict_name`), `remark` = VALUES(`remark`);

INSERT INTO `sys_dict_data` VALUES (530, 1, '启用', '1', 'biz_enable_status', '', 'success', 'Y', 103, 1, '2026-11-16 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `dict_label` = VALUES(`dict_label`), `dict_value` = VALUES(`dict_value`);
INSERT INTO `sys_dict_data` VALUES (531, 2, '停用', '0', 'biz_enable_status', '', 'info', 'N', 103, 1, '2026-11-16 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `dict_label` = VALUES(`dict_label`), `dict_value` = VALUES(`dict_value`);

-- ----------------------------
-- 菜单：广告用户控制（挂 用户数据 2200；前端页 Step 5 落地前可能暂时打不开）
-- ----------------------------
INSERT INTO `sys_menu` VALUES (2350, '广告用户控制', 2200, 3, 'adsUserControl', 'business/user/adsUserControl/index', NULL, 1, 0, 'C', '0', '0', 'business:adsUserControl:list', 'guide', 103, 1, '2026-11-16 00:00:00', NULL, NULL, 'biz_ads_user_control')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `path` = VALUES(`path`), `component` = VALUES(`component`), `perms` = VALUES(`perms`), `remark` = VALUES(`remark`);

INSERT INTO `sys_menu` VALUES (2351, '广告用户控制查询', 2350, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:adsUserControl:query', '#', 103, 1, '2026-11-16 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2352, '广告用户控制新增', 2350, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:adsUserControl:add', '#', 103, 1, '2026-11-16 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2353, '广告用户控制修改', 2350, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:adsUserControl:edit', '#', 103, 1, '2026-11-16 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2354, '广告用户控制删除', 2350, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:adsUserControl:remove', '#', 103, 1, '2026-11-16 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `perms` = VALUES(`perms`);

-- ----------------------------
-- 已有库增量（表已存在且无下列时执行；新建库可忽略）
-- ----------------------------
-- ALTER TABLE `biz_ads_user_control`
--   ADD COLUMN `force_user_ids` varchar(2000) NOT NULL DEFAULT '' COMMENT '测试后门userId，|分隔；命中则直接返回force_user_type' AFTER `test_user_ids`,
--   ADD COLUMN `force_user_type` tinyint(2) NOT NULL DEFAULT '0' COMMENT '后门返回用户类型：0自然 1广告' AFTER `force_user_ids`,
--   ADD COLUMN `dp_force_device_ids` varchar(2000) NOT NULL DEFAULT '' COMMENT '测试设备id，换行分隔；命中则init返回dpForce=1' AFTER `force_user_type`;
