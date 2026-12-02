-- AppAds: 工具箱菜单（业务外：VD 迁移 / 数据修复）
-- Run AFTER v1-notice.sql
-- menu_id 2500 段；避开 push 2300、ads 2350、biz-config 2400

SET NAMES utf8mb4;

-- 推送视频原生导入导出按钮（挂在 noticeVideo 下）
INSERT INTO `sys_menu` VALUES (2365, '推送视频导出', 2360, 5, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:noticeVideo:export', '#', 103, 1, '2026-12-02 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2366, '推送视频导入', 2360, 6, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:noticeVideo:import', '#', 103, 1, '2026-12-02 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);

-- 一级：工具箱
INSERT INTO `sys_menu` VALUES (2500, '工具箱', 0, 90, 'toolbox', NULL, NULL, 1, 0, 'M', '0', '0', '', 'tool', 103, 1, '2026-12-02 00:00:00', NULL, NULL, '业务外临时工具与数据迁移')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `path` = VALUES(`path`), `icon` = VALUES(`icon`), `remark` = VALUES(`remark`);

INSERT INTO `sys_menu` VALUES (2510, '数据迁移', 2500, 1, 'migrate', 'toolbox/migrate/index', NULL, 1, 0, 'C', '0', '0', 'toolbox:migrate:list', '#', 103, 1, '2026-12-02 00:00:00', NULL, NULL, 'app-vd JSON 导入 / 封面转存')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `component` = VALUES(`component`), `perms` = VALUES(`perms`), `remark` = VALUES(`remark`);

INSERT INTO `sys_menu` VALUES (2511, '导入VD文案', 2510, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'toolbox:migrate:importContent', '#', 103, 1, '2026-12-02 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2512, '导入VD视频', 2510, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'toolbox:migrate:importVideo', '#', 103, 1, '2026-12-02 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `perms` = VALUES(`perms`);
INSERT INTO `sys_menu` VALUES (2513, '视频封面压缩', 2510, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'toolbox:migrate:compressImage', '#', 103, 1, '2026-12-02 00:00:00', NULL, NULL, '')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `perms` = VALUES(`perms`);

-- 挂到超级管理员角色（role_id=1）；其它角色请在「角色管理」勾选
INSERT IGNORE INTO `sys_role_menu` (`role_id`, `menu_id`) VALUES
(1, 2365), (1, 2366),
(1, 2500), (1, 2510), (1, 2511), (1, 2512), (1, 2513);
