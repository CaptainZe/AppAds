-- ClapFinder scaffold DML seed
-- Import AFTER ddl.sql into clap_finder
-- Default admin login: admin / admin123

SET NAMES utf8mb4;


-- Records of gen_table
-- ----------------------------

-- ----------------------------

-- Records of gen_table_column
-- ----------------------------

-- ----------------------------

-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config` VALUES (1, '主框架页-默认皮肤样式名称', 'sys.index.skinName', 'skin-blue', 'Y', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '蓝色 skin-blue、绿色 skin-green、紫色 skin-purple、红色 skin-red、黄色 skin-yellow');
INSERT INTO `sys_config` VALUES (2, '用户管理-账号初始密码', 'sys.user.initPassword', '123456', 'Y', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '初始化密码 123456');
INSERT INTO `sys_config` VALUES (3, '主框架页-侧边栏主题', 'sys.index.sideTheme', 'theme-dark', 'Y', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '深色主题theme-dark，浅色主题theme-light');
INSERT INTO `sys_config` VALUES (5, '账号自助-是否开启用户注册功能', 'sys.account.registerUser', 'false', 'Y', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '是否开启注册用户功能（true开启，false关闭）');
INSERT INTO `sys_config` VALUES (11, 'OSS预览列表资源开关', 'sys.oss.previewListResource', 'true', 'Y', 103, 1, '2025-10-11 05:48:43', NULL, NULL, 'true:开启, false:关闭');

-- ----------------------------

-- Records of sys_dept
-- ----------------------------
INSERT INTO `sys_dept` VALUES (100, 0, '0', '默认', 0, NULL, '', '', '0', '0', 103, 1, '2025-10-11 05:48:43', 1, '2025-10-28 13:35:54');
INSERT INTO `sys_dept` VALUES (101, 100, '0,100', '福州公司', 1, NULL, '', '', '0', '0', 103, 1, '2025-10-11 05:48:43', 1, '2025-10-28 13:36:33');
INSERT INTO `sys_dept` VALUES (103, 101, '0,100,101', '研发部门', 1, 1, '15888888888', 'xxx@qq.com', '0', '0', 103, 1, '2025-10-11 05:48:43', 1, '2025-10-28 13:36:40');
INSERT INTO `sys_dept` VALUES (105, 101, '0,100,101', '测试部门', 3, NULL, '15888888888', 'xxx@qq.com', '0', '0', 103, 1, '2025-10-11 05:48:43', NULL, NULL);

-- ----------------------------

-- Records of sys_dict_data
-- ----------------------------
-- 框架系统字典
INSERT INTO `sys_dict_data` VALUES (1, 1, '男', '0', 'sys_user_sex', '', '', 'Y', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '性别男');
INSERT INTO `sys_dict_data` VALUES (2, 2, '女', '1', 'sys_user_sex', '', '', 'N', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '性别女');
INSERT INTO `sys_dict_data` VALUES (3, 3, '未知', '2', 'sys_user_sex', '', '', 'N', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '性别未知');
INSERT INTO `sys_dict_data` VALUES (4, 1, '显示', '0', 'sys_show_hide', '', 'primary', 'Y', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '显示菜单');
INSERT INTO `sys_dict_data` VALUES (5, 2, '隐藏', '1', 'sys_show_hide', '', 'danger', 'N', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '隐藏菜单');
INSERT INTO `sys_dict_data` VALUES (6, 1, '正常', '0', 'sys_normal_disable', '', 'primary', 'Y', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '正常状态');
INSERT INTO `sys_dict_data` VALUES (7, 2, '停用', '1', 'sys_normal_disable', '', 'danger', 'N', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '停用状态');
INSERT INTO `sys_dict_data` VALUES (12, 1, '是', 'Y', 'sys_yes_no', '', 'primary', 'Y', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '系统默认是');
INSERT INTO `sys_dict_data` VALUES (13, 2, '否', 'N', 'sys_yes_no', '', 'danger', 'N', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '系统默认否');
INSERT INTO `sys_dict_data` VALUES (18, 1, '新增', '1', 'sys_oper_type', '', 'info', 'N', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '新增操作');
INSERT INTO `sys_dict_data` VALUES (19, 2, '修改', '2', 'sys_oper_type', '', 'info', 'N', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '修改操作');
INSERT INTO `sys_dict_data` VALUES (20, 3, '删除', '3', 'sys_oper_type', '', 'danger', 'N', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '删除操作');
INSERT INTO `sys_dict_data` VALUES (21, 4, '授权', '4', 'sys_oper_type', '', 'primary', 'N', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '授权操作');
INSERT INTO `sys_dict_data` VALUES (22, 5, '导出', '5', 'sys_oper_type', '', 'warning', 'N', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '导出操作');
INSERT INTO `sys_dict_data` VALUES (23, 6, '导入', '6', 'sys_oper_type', '', 'warning', 'N', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '导入操作');
INSERT INTO `sys_dict_data` VALUES (24, 7, '强退', '7', 'sys_oper_type', '', 'danger', 'N', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '强退操作');
INSERT INTO `sys_dict_data` VALUES (25, 8, '生成代码', '8', 'sys_oper_type', '', 'warning', 'N', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '生成操作');
INSERT INTO `sys_dict_data` VALUES (26, 9, '清空数据', '9', 'sys_oper_type', '', 'danger', 'N', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '清空操作');
INSERT INTO `sys_dict_data` VALUES (27, 1, '成功', '0', 'sys_common_status', '', 'primary', 'N', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '正常状态');
INSERT INTO `sys_dict_data` VALUES (28, 2, '失败', '1', 'sys_common_status', '', 'danger', 'N', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '停用状态');
INSERT INTO `sys_dict_data` VALUES (29, 99, '其他', '0', 'sys_oper_type', '', 'info', 'N', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '其他操作');
INSERT INTO `sys_dict_data` VALUES (35, 0, 'PC', 'pc', 'sys_device_type', '', 'default', 'N', 103, 1, '2025-10-11 05:48:43', NULL, NULL, 'PC');
INSERT INTO `sys_dict_data` VALUES (36, 1, '安卓', 'android', 'sys_device_type', '', 'default', 'N', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '安卓');
INSERT INTO `sys_dict_data` VALUES (37, 2, 'iOS', 'ios', 'sys_device_type', '', 'default', 'N', 103, 1, '2025-10-11 05:48:43', NULL, NULL, 'iOS');
-- app_support_country（全球码 ALL，与 BaseConstant.COUNTRY_ALL 一致）
INSERT INTO `sys_dict_data` VALUES (200, 0, '全球', 'ALL', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (201, 1, '中国', 'CN', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (202, 2, '美国', 'US', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (203, 3, '阿根廷', 'AR', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (204, 4, '澳大利亚', 'AU', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (205, 5, '孟加拉国', 'BD', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (206, 6, '巴西', 'BR', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (207, 7, '白俄罗斯', 'BY', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (208, 8, '加拿大', 'CA', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (209, 9, '智利', 'CL', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (210, 10, '哥伦比亚', 'CO', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (211, 11, '德国', 'DE', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (212, 12, '埃及', 'EG', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (213, 13, '西班牙', 'ES', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (214, 14, '法国', 'FR', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (215, 15, '英国', 'GB', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (216, 16, '圭亚那', 'GY', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (217, 17, '印尼', 'ID', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (218, 18, '印度', 'IN', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (219, 19, '意大利', 'IT', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (220, 20, '日本', 'JP', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (221, 21, '韩国', 'KR', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (222, 22, '墨西哥', 'MX', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (223, 23, '新西兰', 'NZ', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (224, 24, '秘鲁', 'PE', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (225, 25, '菲律宾', 'PH', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (226, 26, '巴基斯坦', 'PK', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (227, 27, '波兰', 'PL', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (228, 28, '葡萄牙', 'PT', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (229, 29, '罗马尼亚', 'RO', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (230, 30, '俄罗斯', 'RU', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (231, 31, '沙特阿拉伯', 'SA', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (232, 32, '新加坡', 'SG', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (233, 33, '泰国', 'TH', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (234, 34, '土耳其', 'TR', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (235, 35, '乌拉圭', 'UY', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (236, 36, '委内瑞拉', 'VE', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (237, 37, '越南', 'VN', 'app_support_country', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
-- app_support_language
INSERT INTO `sys_dict_data` VALUES (300, 0, '通用', 'all', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (301, 1, '中文', 'zh_CN', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (302, 2, '中文繁体', 'zh_TW', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (303, 3, '英语', 'en', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (304, 4, '阿拉伯语', 'arb', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (305, 5, '孟加拉语', 'bn', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (306, 6, '德语', 'de', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (307, 7, '西班牙语', 'es', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (308, 8, '法语', 'fr', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (309, 9, '印地语', 'hi', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (310, 10, '印尼语', 'id', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (311, 11, '意大利语', 'it', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (312, 12, '日语', 'jp', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (313, 13, '韩语', 'kr', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (314, 14, '马来语', 'ms', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (315, 15, '波兰语', 'pl', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (316, 16, '葡萄牙语', 'pt', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (317, 17, '巴西葡萄牙语', 'pt_br', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (318, 18, '罗马尼亚语', 'ro', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (319, 19, '俄语', 'ru', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (320, 20, '泰米尔语', 'ta', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (321, 21, '泰语', 'th', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (322, 22, '菲律宾语', 'tl', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (323, 23, '土耳其语', 'tr', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (324, 24, '乌尔都语', 'ur', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (325, 25, '越南语', 'vn', 'app_support_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
-- app_multi_language
INSERT INTO `sys_dict_data` VALUES (400, 0, '默认', 'default', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (401, 1, '中文', 'zh_CN', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (402, 2, '中文繁体', 'zh_TW', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (403, 3, '英语', 'en', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (404, 4, '阿拉伯语', 'arb', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (405, 5, '孟加拉语', 'bn', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (406, 6, '德语', 'de', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (407, 7, '西班牙语', 'es', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (408, 8, '法语', 'fr', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (409, 9, '印地语', 'hi', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (410, 10, '印尼语', 'id', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (411, 11, '意大利语', 'it', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (412, 12, '日语', 'jp', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (413, 13, '韩语', 'kr', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (414, 14, '马来语', 'ms', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (415, 15, '波兰语', 'pl', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (416, 16, '葡萄牙语', 'pt', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (417, 17, '巴西葡萄牙语', 'pt_br', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (418, 18, '罗马尼亚语', 'ro', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (419, 19, '俄语', 'ru', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (420, 20, '泰米尔语', 'ta', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (421, 21, '泰语', 'th', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (422, 22, '菲律宾语', 'tl', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (423, 23, '土耳其语', 'tr', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (424, 24, '乌尔都语', 'ur', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (425, 25, '越南语', 'vn', 'app_multi_language', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
-- 业务其它字典
INSERT INTO `sys_dict_data` VALUES (98, 0, '未上架', '0', 'logic_data_status', '', 'primary', 'N', 103, 1, '2025-10-29 14:36:12', 1, '2025-10-29 14:36:12', '');
INSERT INTO `sys_dict_data` VALUES (100, 1, '上架', '1', 'logic_data_status', '', 'success', 'N', 103, 1, '2025-10-29 14:36:22', 1, '2025-10-29 14:36:48', '');
INSERT INTO `sys_dict_data` VALUES (102, 2, '删除', '2', 'logic_data_status', '', 'danger', 'N', 103, 1, '2025-10-29 14:36:35', 1, '2025-10-29 14:36:35', '');
INSERT INTO `sys_dict_data` VALUES (104, 0, '后端', '1', 'front_or_back', '', 'primary', 'N', 103, 1, '2025-10-29 14:37:12', 1, '2025-10-29 14:37:12', '');
INSERT INTO `sys_dict_data` VALUES (106, 1, '前端', '2', 'front_or_back', '', 'primary', 'N', 103, 1, '2025-10-29 14:37:19', 1, '2025-10-29 14:37:19', '');
INSERT INTO `sys_dict_data` VALUES (108, 0, 'Android', '1', 'client_os', '', 'primary', 'N', 103, 1, '2025-10-29 15:22:26', 1, '2025-10-29 15:22:26', '');
INSERT INTO `sys_dict_data` VALUES (110, 1, 'IOS', '2', 'client_os', '', 'primary', 'N', 103, 1, '2025-10-29 15:22:35', 1, '2025-10-29 15:22:35', '');
INSERT INTO `sys_dict_data` VALUES (112, 2, 'WEB', '3', 'client_os', '', 'primary', 'N', 103, 1, '2025-10-29 15:22:42', 1, '2025-10-29 15:22:42', '');
-- package_config_status：互斥四态（0 下架 / 1 已上架 / 10 在投 / 11 停投）
INSERT INTO `sys_dict_data` VALUES (114, 0, '已下架', '0', 'package_config_status', '', 'info', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '');
INSERT INTO `sys_dict_data` VALUES (116, 1, '已上架', '1', 'package_config_status', '', 'primary', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '上架但未进入投放');
INSERT INTO `sys_dict_data` VALUES (117, 2, '在投', '10', 'package_config_status', '', 'success', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '已上架且投放中');
INSERT INTO `sys_dict_data` VALUES (118, 3, '停投', '11', 'package_config_status', '', 'warning', 'N', 103, 1, '2026-11-10 00:00:00', NULL, NULL, '已上架但停止投放');
INSERT INTO `sys_dict_data` VALUES (122, 0, '不强制', '0', 'force_update_type', '', 'primary', 'N', 103, 1, '2025-10-29 16:28:54', 1, '2025-10-29 16:28:54', '');
INSERT INTO `sys_dict_data` VALUES (124, 1, '强制', '1', 'force_update_type', '', 'primary', 'N', 103, 1, '2025-10-29 16:29:03', 1, '2025-10-29 16:29:03', '');
INSERT INTO `sys_dict_data` VALUES (126, 2, '半强制', '2', 'force_update_type', '', 'primary', 'N', 103, 1, '2025-10-29 16:29:11', 1, '2025-10-29 16:29:11', '');
INSERT INTO `sys_dict_data` VALUES (128, 0, '跳转本体', '0', 'remind_type', '', 'primary', 'N', 103, 1, '2025-10-29 16:29:24', 1, '2025-10-29 16:29:24', '');
INSERT INTO `sys_dict_data` VALUES (130, 1, '跳转到指定地址', '1', 'remind_type', '', 'primary', 'N', 103, 1, '2025-10-29 16:29:34', 1, '2025-10-29 16:29:34', '');
INSERT INTO `sys_dict_data` VALUES (132, 1, '优先google商店', '1', 'update_method', '', 'primary', 'N', 103, 1, '2025-10-29 16:29:48', 1, '2025-10-29 16:29:48', '');
INSERT INTO `sys_dict_data` VALUES (134, 2, '优先应用内', '2', 'update_method', '', 'primary', 'N', 103, 1, '2025-10-29 16:29:56', 1, '2025-10-29 16:29:56', '');
INSERT INTO `sys_dict_data` VALUES (136, 0, '游客', '0', 'user_account_type', '', 'primary', 'N', 103, 1, '2025-10-29 16:31:22', 1, '2025-10-29 16:31:22', '');
INSERT INTO `sys_dict_data` VALUES (138, 1, 'Email', '1', 'user_account_type', '', 'primary', 'N', 103, 1, '2025-10-29 16:31:30', 1, '2025-10-29 16:31:55', '');
INSERT INTO `sys_dict_data` VALUES (140, 2, 'Facebook', '2', 'user_account_type', '', 'primary', 'N', 103, 1, '2025-10-29 16:31:38', 1, '2025-10-29 16:31:58', '');
INSERT INTO `sys_dict_data` VALUES (142, 3, 'Google', '3', 'user_account_type', '', 'primary', 'N', 103, 1, '2025-10-29 16:31:48', 1, '2025-10-29 16:31:48', '');
INSERT INTO `sys_dict_data` VALUES (144, 0, '自然用户', '0', 'user_type', '', 'primary', 'N', 103, 1, '2025-10-29 16:32:22', 1, '2025-10-29 16:32:22', '');
INSERT INTO `sys_dict_data` VALUES (146, 1, '广告用户', '1', 'user_type', '', 'primary', 'N', 103, 1, '2025-10-29 16:32:29', 1, '2025-10-29 16:32:34', '');
INSERT INTO `sys_dict_data` VALUES (152, 0, '否', '0', 'yes_or_no', '', 'info', 'N', 103, 1, '2025-10-31 17:15:44', 1, '2025-10-31 17:15:44', '');
INSERT INTO `sys_dict_data` VALUES (154, 1, '是', '1', 'yes_or_no', '', 'primary', 'N', 103, 1, '2025-10-31 17:15:56', 1, '2025-10-31 17:15:56', '');

-- ----------------------------

-- Records of sys_dict_type
-- ----------------------------
INSERT INTO `sys_dict_type` VALUES (1, '用户性别', 'sys_user_sex', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '用户性别列表');
INSERT INTO `sys_dict_type` VALUES (2, '菜单状态', 'sys_show_hide', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '菜单状态列表');
INSERT INTO `sys_dict_type` VALUES (3, '系统开关', 'sys_normal_disable', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '系统开关列表');
INSERT INTO `sys_dict_type` VALUES (6, '系统是否', 'sys_yes_no', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '系统是否列表');
INSERT INTO `sys_dict_type` VALUES (9, '操作类型', 'sys_oper_type', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '操作类型列表');
INSERT INTO `sys_dict_type` VALUES (10, '系统状态', 'sys_common_status', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '登录状态列表');
INSERT INTO `sys_dict_type` VALUES (12, '设备类型', 'sys_device_type', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '客户端设备类型');
INSERT INTO `sys_dict_type` VALUES (16, 'APP支持国家', 'app_support_country', 103, 1, '2025-10-29 13:29:14', 1, '2026-11-10 00:00:00', '全球码 ALL');
INSERT INTO `sys_dict_type` VALUES (20, 'APP支持语言', 'app_support_language', 103, 1, '2025-10-29 13:35:37', 1, '2026-11-10 00:00:00', '通用码 all');
INSERT INTO `sys_dict_type` VALUES (22, 'APP多语言配置', 'app_multi_language', 103, 1, '2025-10-29 13:35:59', 1, '2026-11-10 00:00:00', '');
INSERT INTO `sys_dict_type` VALUES (24, '前后端类型', 'front_or_back', 103, 1, '2025-10-29 14:32:46', 1, '2025-10-29 14:32:46', '');
INSERT INTO `sys_dict_type` VALUES (26, '逻辑数据状态', 'logic_data_status', 103, 1, '2025-10-29 14:33:19', 1, '2025-10-29 14:33:19', '');
INSERT INTO `sys_dict_type` VALUES (30, '客户端操作系统', 'client_os', 103, 1, '2025-10-29 15:22:12', 1, '2025-10-29 15:22:12', '版本/用户/分包/反馈共用');
INSERT INTO `sys_dict_type` VALUES (32, '分包状态', 'package_config_status', 103, 1, '2025-10-29 16:18:20', 1, '2026-11-10 00:00:00', '互斥：0下架/1已上架/10在投/11停投');
INSERT INTO `sys_dict_type` VALUES (36, '强制类型', 'force_update_type', 103, 1, '2025-10-29 16:28:01', 1, '2025-10-29 16:28:01', 'appVersion');
INSERT INTO `sys_dict_type` VALUES (38, '通知类型', 'remind_type', 103, 1, '2025-10-29 16:28:20', 1, '2025-10-29 16:28:20', 'appVersion');
INSERT INTO `sys_dict_type` VALUES (40, '更新方式', 'update_method', 103, 1, '2025-10-29 16:28:39', 1, '2025-10-29 16:28:39', 'appVersion');
INSERT INTO `sys_dict_type` VALUES (42, '用户账号类型', 'user_account_type', 103, 1, '2025-10-29 16:30:27', 1, '2025-10-29 16:30:27', '');
INSERT INTO `sys_dict_type` VALUES (44, '用户类型', 'user_type', 103, 1, '2025-10-29 16:30:36', 1, '2025-10-29 16:30:36', '');
INSERT INTO `sys_dict_type` VALUES (48, '是否', 'yes_or_no', 103, 1, '2025-10-31 17:15:04', 1, '2025-10-31 17:15:04', '');

-- ----------------------------

-- Records of sys_logininfor
-- ----------------------------

-- ----------------------------

-- Records of sys_menu
-- ----------------------------
INSERT INTO `sys_menu` VALUES (1, '系统管理', 0, 1, 'system', NULL, '', 1, 0, 'M', '0', '0', '', 'system', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '系统管理目录');
INSERT INTO `sys_menu` VALUES (2, '系统监控', 0, 2, 'monitor', NULL, '', 1, 0, 'M', '0', '0', '', 'monitor', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '系统监控目录');
INSERT INTO `sys_menu` VALUES (3, '系统工具', 0, 3, 'tool', NULL, '', 1, 0, 'M', '0', '0', '', 'tool', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '系统工具目录');
INSERT INTO `sys_menu` VALUES (100, '用户管理', 1, 1, 'user', 'system/user/index', '', 1, 0, 'C', '0', '0', 'system:user:list', 'user', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '用户管理菜单');
INSERT INTO `sys_menu` VALUES (101, '角色管理', 1, 2, 'role', 'system/role/index', '', 1, 0, 'C', '0', '0', 'system:role:list', 'peoples', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '角色管理菜单');
INSERT INTO `sys_menu` VALUES (102, '菜单管理', 1, 3, 'menu', 'system/menu/index', '', 1, 0, 'C', '0', '0', 'system:menu:list', 'tree-table', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '菜单管理菜单');
INSERT INTO `sys_menu` VALUES (103, '部门管理', 1, 4, 'dept', 'system/dept/index', '', 1, 0, 'C', '0', '0', 'system:dept:list', 'tree', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '部门管理菜单');
INSERT INTO `sys_menu` VALUES (105, '字典管理', 1, 5, 'dict', 'system/dict/index', '', 1, 0, 'C', '0', '0', 'system:dict:list', 'dict', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '字典管理菜单');
INSERT INTO `sys_menu` VALUES (106, '参数设置', 1, 6, 'config', 'system/config/index', '', 1, 0, 'C', '0', '0', 'system:config:list', 'edit', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '参数设置菜单');
INSERT INTO `sys_menu` VALUES (108, '日志管理', 1, 7, 'log', '', '', 1, 0, 'M', '0', '0', '', 'log', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '日志管理菜单');
INSERT INTO `sys_menu` VALUES (109, '在线用户', 2, 1, 'online', 'monitor/online/index', '', 1, 0, 'C', '0', '0', 'monitor:online:list', 'online', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '在线用户菜单');
INSERT INTO `sys_menu` VALUES (113, '缓存监控', 2, 2, 'cache', 'monitor/cache/index', '', 1, 0, 'C', '0', '0', 'monitor:cache:list', 'redis', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '缓存监控菜单');
INSERT INTO `sys_menu` VALUES (115, '代码生成', 3, 1, 'gen', 'tool/gen/index', '', 1, 0, 'C', '0', '0', 'tool:gen:list', 'code', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '代码生成菜单');
INSERT INTO `sys_menu` VALUES (118, '文件管理', 1, 8, 'oss', 'system/oss/index', '', 1, 0, 'C', '0', '0', 'system:oss:list', 'upload', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '文件管理菜单');
INSERT INTO `sys_menu` VALUES (500, '操作日志', 108, 1, 'operlog', 'monitor/operlog/index', '', 1, 0, 'C', '0', '0', 'monitor:operlog:list', 'form', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '操作日志菜单');
INSERT INTO `sys_menu` VALUES (501, '登录日志', 108, 2, 'logininfor', 'monitor/logininfor/index', '', 1, 0, 'C', '0', '0', 'monitor:logininfor:list', 'logininfor', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '登录日志菜单');
INSERT INTO `sys_menu` VALUES (1001, '用户查询', 100, 1, '', '', '', 1, 0, 'F', '0', '0', 'system:user:query', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1002, '用户新增', 100, 2, '', '', '', 1, 0, 'F', '0', '0', 'system:user:add', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1003, '用户修改', 100, 3, '', '', '', 1, 0, 'F', '0', '0', 'system:user:edit', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1004, '用户删除', 100, 4, '', '', '', 1, 0, 'F', '0', '0', 'system:user:remove', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1005, '用户导出', 100, 5, '', '', '', 1, 0, 'F', '0', '0', 'system:user:export', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1006, '用户导入', 100, 6, '', '', '', 1, 0, 'F', '0', '0', 'system:user:import', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1007, '重置密码', 100, 7, '', '', '', 1, 0, 'F', '0', '0', 'system:user:resetPwd', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1008, '角色查询', 101, 1, '', '', '', 1, 0, 'F', '0', '0', 'system:role:query', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1009, '角色新增', 101, 2, '', '', '', 1, 0, 'F', '0', '0', 'system:role:add', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1010, '角色修改', 101, 3, '', '', '', 1, 0, 'F', '0', '0', 'system:role:edit', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1011, '角色删除', 101, 4, '', '', '', 1, 0, 'F', '0', '0', 'system:role:remove', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1012, '角色导出', 101, 5, '', '', '', 1, 0, 'F', '0', '0', 'system:role:export', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1013, '菜单查询', 102, 1, '', '', '', 1, 0, 'F', '0', '0', 'system:menu:query', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1014, '菜单新增', 102, 2, '', '', '', 1, 0, 'F', '0', '0', 'system:menu:add', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1015, '菜单修改', 102, 3, '', '', '', 1, 0, 'F', '0', '0', 'system:menu:edit', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1016, '菜单删除', 102, 4, '', '', '', 1, 0, 'F', '0', '0', 'system:menu:remove', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1017, '部门查询', 103, 1, '', '', '', 1, 0, 'F', '0', '0', 'system:dept:query', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1018, '部门新增', 103, 2, '', '', '', 1, 0, 'F', '0', '0', 'system:dept:add', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1019, '部门修改', 103, 3, '', '', '', 1, 0, 'F', '0', '0', 'system:dept:edit', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1020, '部门删除', 103, 4, '', '', '', 1, 0, 'F', '0', '0', 'system:dept:remove', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1026, '字典查询', 105, 1, '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:query', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1027, '字典新增', 105, 2, '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:add', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1028, '字典修改', 105, 3, '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:edit', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1029, '字典删除', 105, 4, '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:remove', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1030, '字典导出', 105, 5, '#', '', '', 1, 0, 'F', '0', '0', 'system:dict:export', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1031, '参数查询', 106, 1, '#', '', '', 1, 0, 'F', '0', '0', 'system:config:query', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1032, '参数新增', 106, 2, '#', '', '', 1, 0, 'F', '0', '0', 'system:config:add', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1033, '参数修改', 106, 3, '#', '', '', 1, 0, 'F', '0', '0', 'system:config:edit', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1034, '参数删除', 106, 4, '#', '', '', 1, 0, 'F', '0', '0', 'system:config:remove', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1035, '参数导出', 106, 5, '#', '', '', 1, 0, 'F', '0', '0', 'system:config:export', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1040, '操作查询', 500, 1, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:query', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1041, '操作删除', 500, 2, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:remove', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1042, '日志导出', 500, 4, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:operlog:export', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1043, '登录查询', 501, 1, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:query', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1044, '登录删除', 501, 2, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:remove', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1045, '日志导出', 501, 3, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:export', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1046, '在线查询', 109, 1, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:online:query', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1047, '批量强退', 109, 2, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:online:batchLogout', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1048, '单条强退', 109, 3, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:online:forceLogout', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1050, '账户解锁', 501, 4, '#', '', '', 1, 0, 'F', '0', '0', 'monitor:logininfor:unlock', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1055, '生成查询', 115, 1, '#', '', '', 1, 0, 'F', '0', '0', 'tool:gen:query', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1056, '生成修改', 115, 2, '#', '', '', 1, 0, 'F', '0', '0', 'tool:gen:edit', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1057, '生成删除', 115, 3, '#', '', '', 1, 0, 'F', '0', '0', 'tool:gen:remove', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1058, '导入代码', 115, 4, '#', '', '', 1, 0, 'F', '0', '0', 'tool:gen:import', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1059, '预览代码', 115, 5, '#', '', '', 1, 0, 'F', '0', '0', 'tool:gen:preview', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1060, '生成代码', 115, 6, '#', '', '', 1, 0, 'F', '0', '0', 'tool:gen:code', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1600, '文件查询', 118, 1, '#', '', '', 1, 0, 'F', '0', '0', 'system:oss:query', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1601, '文件上传', 118, 2, '#', '', '', 1, 0, 'F', '0', '0', 'system:oss:upload', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1602, '文件下载', 118, 3, '#', '', '', 1, 0, 'F', '0', '0', 'system:oss:download', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (1603, '文件删除', 118, 4, '#', '', '', 1, 0, 'F', '0', '0', 'system:oss:remove', '#', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2100, '基础配置', 0, 4, 'base', NULL, NULL, 1, 0, 'M', '0', '0', NULL, 'component', 103, 1, '2026-11-05 00:00:00', NULL, NULL, 'business/base');
INSERT INTO `sys_menu` VALUES (2200, '用户数据', 0, 5, 'bizUser', NULL, NULL, 1, 0, 'M', '0', '0', NULL, 'peoples', 103, 1, '2026-11-05 00:00:00', NULL, NULL, 'business/user');
INSERT INTO `sys_menu` VALUES (2040, '应用包管理', 2100, 1, 'packageConfig', 'business/base/packageConfig/index', NULL, 1, 0, 'C', '0', '0', 'business:packageConfig:list', '#', 103, 1, '2025-10-29 08:56:21', NULL, NULL, '分包配置菜单');
INSERT INTO `sys_menu` VALUES (2041, '应用包管理查询', 2040, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:packageConfig:query', '#', 103, 1, '2025-10-29 08:56:21', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2042, '应用包管理新增', 2040, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:packageConfig:add', '#', 103, 1, '2025-10-29 08:56:21', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2043, '应用包管理修改', 2040, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:packageConfig:edit', '#', 103, 1, '2025-10-29 08:56:21', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2044, '应用包管理删除', 2040, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:packageConfig:remove', '#', 103, 1, '2025-10-29 08:56:21', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2045, '应用包管理导出', 2040, 5, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:packageConfig:export', '#', 103, 1, '2025-10-29 08:56:21', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2020, '参数管理', 2100, 2, 'appConfig', 'business/base/appConfig/index', NULL, 1, 0, 'C', '0', '0', 'business:appConfig:list', '#', 103, 1, '2025-10-29 06:39:55', 1, '2025-10-29 18:10:06', 'APP参数配置管理菜单');
INSERT INTO `sys_menu` VALUES (2021, '参数管理查询', 2020, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appConfig:query', '#', 103, 1, '2025-10-29 06:39:55', 1, '2025-10-29 14:51:38', '');
INSERT INTO `sys_menu` VALUES (2022, '参数管理新增', 2020, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appConfig:add', '#', 103, 1, '2025-10-29 06:39:55', 1, '2025-10-29 14:51:44', '');
INSERT INTO `sys_menu` VALUES (2023, '参数管理修改', 2020, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appConfig:edit', '#', 103, 1, '2025-10-29 06:39:55', 1, '2025-10-29 14:51:49', '');
INSERT INTO `sys_menu` VALUES (2024, '参数管理删除', 2020, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appConfig:remove', '#', 103, 1, '2025-10-29 06:39:55', 1, '2025-10-29 14:51:54', '');
INSERT INTO `sys_menu` VALUES (2025, '参数管理导出', 2020, 5, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appConfig:export', '#', 103, 1, '2025-10-29 06:39:55', 1, '2025-10-29 14:51:58', '');
INSERT INTO `sys_menu` VALUES (2026, '参数管理导入', 2020, 6, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appConfig:import', '#', 103, 1, '2025-10-29 06:39:55', 1, '2025-10-29 14:51:58', '');
INSERT INTO `sys_menu` VALUES (2050, '文案管理', 2100, 3, 'appCopy', 'business/base/appCopy/index', NULL, 1, 0, 'C', '0', '0', 'business:appCopy:list', '#', 103, 1, '2025-10-30 08:21:02', 1, '2025-10-30 16:43:10', 'APP文案管理菜单');
INSERT INTO `sys_menu` VALUES (2051, '文案管理查询', 2050, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appCopy:query', '#', 103, 1, '2025-10-30 08:21:02', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2052, '文案管理新增', 2050, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appCopy:add', '#', 103, 1, '2025-10-30 08:21:02', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2053, '文案管理修改', 2050, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appCopy:edit', '#', 103, 1, '2025-10-30 08:21:02', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2054, '文案管理删除', 2050, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appCopy:remove', '#', 103, 1, '2025-10-30 08:21:02', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2055, '文案管理导出', 2050, 5, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appCopy:export', '#', 103, 1, '2025-10-30 08:21:02', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2056, '文案管理导入', 2050, 6, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appCopy:import', '#', 103, 1, '2025-10-30 08:21:02', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2030, '版本管理', 2100, 4, 'appVersion', 'business/base/appVersion/index', NULL, 1, 0, 'C', '0', '0', 'business:appVersion:list', '#', 103, 1, '2025-10-29 08:56:16', 1, '2025-10-29 18:10:12', 'App版本管理菜单');
INSERT INTO `sys_menu` VALUES (2031, '版本管理查询', 2030, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appVersion:query', '#', 103, 1, '2025-10-29 08:56:16', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2032, '版本管理新增', 2030, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appVersion:add', '#', 103, 1, '2025-10-29 08:56:16', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2033, '版本管理修改', 2030, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appVersion:edit', '#', 103, 1, '2025-10-29 08:56:16', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2034, '版本管理删除', 2030, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appVersion:remove', '#', 103, 1, '2025-10-29 08:56:16', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2035, '版本管理导出', 2030, 5, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appVersion:export', '#', 103, 1, '2025-10-29 08:56:16', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2110, '客户端参数', 2100, 5, 'appParams', 'business/base/appParams/index', NULL, 1, 0, 'C', '0', '0', 'business:appParams:list', '#', 103, 1, '2026-11-05 00:00:00', NULL, NULL, 'biz_app_params');
INSERT INTO `sys_menu` VALUES (2111, '客户端参数查询', 2110, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appParams:query', '#', 103, 1, '2026-11-05 00:00:00', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2112, '客户端参数新增', 2110, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appParams:add', '#', 103, 1, '2026-11-05 00:00:00', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2113, '客户端参数修改', 2110, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appParams:edit', '#', 103, 1, '2026-11-05 00:00:00', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2114, '客户端参数删除', 2110, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:appParams:remove', '#', 103, 1, '2026-11-05 00:00:00', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2080, '凭证管理', 2100, 6, 'cert', 'business/base/cert/index', NULL, 1, 0, 'C', '0', '0', 'business:cert:list', '#', 103, 1, '2025-10-29 08:56:21', NULL, NULL, '凭证管理菜单');
INSERT INTO `sys_menu` VALUES (2081, '凭证管理查询', 2080, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:cert:query', '#', 103, 1, '2025-10-29 08:56:21', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2082, '凭证管理新增', 2080, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:cert:add', '#', 103, 1, '2025-10-29 08:56:21', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2083, '凭证管理修改', 2080, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:cert:edit', '#', 103, 1, '2025-10-29 08:56:21', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2084, '凭证管理删除', 2080, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:cert:remove', '#', 103, 1, '2025-10-29 08:56:21', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2070, '用户列表', 2200, 1, 'account', 'business/user/user/index', NULL, 1, 0, 'C', '0', '0', 'bizUser:user:list', '#', 103, 1, '2025-10-31 08:34:08', NULL, NULL, '用户列表');
INSERT INTO `sys_menu` VALUES (2071, '用户列表查询', 2070, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'bizUser:user:query', '#', 103, 1, '2025-10-31 08:34:08', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2072, '用户列表新增', 2070, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'bizUser:user:add', '#', 103, 1, '2025-10-31 08:34:08', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2073, '用户列表修改', 2070, 3, '#', '', NULL, 1, 0, 'F', '0', '0', 'bizUser:user:edit', '#', 103, 1, '2025-10-31 08:34:08', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2074, '用户列表删除', 2070, 4, '#', '', NULL, 1, 0, 'F', '0', '0', 'bizUser:user:remove', '#', 103, 1, '2025-10-31 08:34:08', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2075, '用户列表导出', 2070, 5, '#', '', NULL, 1, 0, 'F', '0', '0', 'bizUser:user:export', '#', 103, 1, '2025-10-31 08:34:08', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2002, '用户反馈', 2200, 2, 'userFeedback', 'business/user/userFeedback/index', NULL, 1, 0, 'C', '0', '0', 'business:userFeedback:list', '#', 103, 1, '2026-11-05 00:00:00', NULL, NULL, 'biz_user_feedback');
INSERT INTO `sys_menu` VALUES (2003, '用户反馈查询', 2002, 1, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:userFeedback:query', '#', 103, 1, '2026-11-05 00:00:00', NULL, NULL, '');
INSERT INTO `sys_menu` VALUES (2007, '用户反馈导出', 2002, 2, '#', '', NULL, 1, 0, 'F', '0', '0', 'business:userFeedback:export', '#', 103, 1, '2026-11-05 00:00:00', NULL, NULL, '');
-- ----------------------------

-- Records of sys_oper_log
-- ----------------------------

-- ----------------------------

-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, '超级管理员', 'superadmin', 1, '1', 1, 1, '0', '0', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '超级管理员');
INSERT INTO `sys_role` VALUES (2, '普通角色', 'common', 2, '2', 1, 1, '0', '0', 103, 1, '2025-10-11 05:48:43', NULL, NULL, '普通角色');

-- ----------------------------

-- Records of sys_role_dept
-- ----------------------------
INSERT INTO `sys_role_dept` VALUES (2, 100);
INSERT INTO `sys_role_dept` VALUES (2, 101);
INSERT INTO `sys_role_dept` VALUES (2, 105);

-- ----------------------------

-- Records of sys_role_menu
-- ----------------------------
INSERT INTO `sys_role_menu` VALUES (2, 1);
INSERT INTO `sys_role_menu` VALUES (2, 2);
INSERT INTO `sys_role_menu` VALUES (2, 3);
INSERT INTO `sys_role_menu` VALUES (2, 100);
INSERT INTO `sys_role_menu` VALUES (2, 101);
INSERT INTO `sys_role_menu` VALUES (2, 102);
INSERT INTO `sys_role_menu` VALUES (2, 103);
INSERT INTO `sys_role_menu` VALUES (2, 105);
INSERT INTO `sys_role_menu` VALUES (2, 106);
INSERT INTO `sys_role_menu` VALUES (2, 108);
INSERT INTO `sys_role_menu` VALUES (2, 109);
INSERT INTO `sys_role_menu` VALUES (2, 113);
INSERT INTO `sys_role_menu` VALUES (2, 115);
INSERT INTO `sys_role_menu` VALUES (2, 500);
INSERT INTO `sys_role_menu` VALUES (2, 501);
INSERT INTO `sys_role_menu` VALUES (2, 1001);
INSERT INTO `sys_role_menu` VALUES (2, 1002);
INSERT INTO `sys_role_menu` VALUES (2, 1003);
INSERT INTO `sys_role_menu` VALUES (2, 1004);
INSERT INTO `sys_role_menu` VALUES (2, 1005);
INSERT INTO `sys_role_menu` VALUES (2, 1006);
INSERT INTO `sys_role_menu` VALUES (2, 1007);
INSERT INTO `sys_role_menu` VALUES (2, 1008);
INSERT INTO `sys_role_menu` VALUES (2, 1009);
INSERT INTO `sys_role_menu` VALUES (2, 1010);
INSERT INTO `sys_role_menu` VALUES (2, 1011);
INSERT INTO `sys_role_menu` VALUES (2, 1012);
INSERT INTO `sys_role_menu` VALUES (2, 1013);
INSERT INTO `sys_role_menu` VALUES (2, 1014);
INSERT INTO `sys_role_menu` VALUES (2, 1015);
INSERT INTO `sys_role_menu` VALUES (2, 1016);
INSERT INTO `sys_role_menu` VALUES (2, 1017);
INSERT INTO `sys_role_menu` VALUES (2, 1018);
INSERT INTO `sys_role_menu` VALUES (2, 1019);
INSERT INTO `sys_role_menu` VALUES (2, 1020);
INSERT INTO `sys_role_menu` VALUES (2, 1026);
INSERT INTO `sys_role_menu` VALUES (2, 1027);
INSERT INTO `sys_role_menu` VALUES (2, 1028);
INSERT INTO `sys_role_menu` VALUES (2, 1029);
INSERT INTO `sys_role_menu` VALUES (2, 1030);
INSERT INTO `sys_role_menu` VALUES (2, 1031);
INSERT INTO `sys_role_menu` VALUES (2, 1032);
INSERT INTO `sys_role_menu` VALUES (2, 1033);
INSERT INTO `sys_role_menu` VALUES (2, 1034);
INSERT INTO `sys_role_menu` VALUES (2, 1035);
INSERT INTO `sys_role_menu` VALUES (2, 1040);
INSERT INTO `sys_role_menu` VALUES (2, 1041);
INSERT INTO `sys_role_menu` VALUES (2, 1042);
INSERT INTO `sys_role_menu` VALUES (2, 1043);
INSERT INTO `sys_role_menu` VALUES (2, 1044);
INSERT INTO `sys_role_menu` VALUES (2, 1045);
INSERT INTO `sys_role_menu` VALUES (2, 1046);
INSERT INTO `sys_role_menu` VALUES (2, 1047);
INSERT INTO `sys_role_menu` VALUES (2, 1048);
INSERT INTO `sys_role_menu` VALUES (2, 1050);
INSERT INTO `sys_role_menu` VALUES (2, 1055);
INSERT INTO `sys_role_menu` VALUES (2, 1056);
INSERT INTO `sys_role_menu` VALUES (2, 1057);
INSERT INTO `sys_role_menu` VALUES (2, 1058);
INSERT INTO `sys_role_menu` VALUES (2, 1059);
INSERT INTO `sys_role_menu` VALUES (2, 1060);
INSERT INTO `sys_role_menu` VALUES (2, 118);
INSERT INTO `sys_role_menu` VALUES (2, 1600);
INSERT INTO `sys_role_menu` VALUES (2, 1601);
INSERT INTO `sys_role_menu` VALUES (2, 1602);
INSERT INTO `sys_role_menu` VALUES (2, 1603);

-- ----------------------------

-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 103, 'admin', 'admin', 'sys_user', 'admin@igg.gmail', '13888888888', '1', '', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '0:0:0:0:0:0:0:1', '2025-11-03 16:47:14', 103, 1, '2025-10-11 05:48:43', 1, '2025-11-03 16:47:14', '管理员');

-- ----------------------------

-- Records of sys_user_role
-- ----------------------------
INSERT INTO `sys_user_role` VALUES (1, 1);

