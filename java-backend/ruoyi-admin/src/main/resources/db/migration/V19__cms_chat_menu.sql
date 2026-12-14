-- ============================================================
-- V19__cms_chat_menu.sql
-- ------------------------------------------------------------
-- 目的：
--   为「在线客服」管理端新增菜单与按钮权限，并授权超管角色（role_id=1）。
--   封面固定 menu_id 区间 2700-2724，避免自增 id 漂移导致授权失效。
--
-- 影响表：sys_menu、sys_role_menu
-- 可重复执行：是（固定 menu_id + ON DUPLICATE KEY UPDATE；授权带 NOT EXISTS）
--
-- 菜单结构：
--   2700 在线客服（M, parent_id=0, path=chat）
--     ├─ 2701 会话管理（C, path=conversation, component=cms/chat/index）
--     │    2705 list / 2706 query / 2707 reply / 2708 close / 2709 remove
--     └─ 2702 平台对接（C, path=platform, component=cms/chatPlatform/index）
--          2710 list / 2711 query / 2712 add / 2713 edit / 2714 remove / 2715 test / 2716 log
--
-- 回滚方式：
--   DELETE FROM `sys_role_menu` WHERE `menu_id` BETWEEN 2700 AND 2724;
--   DELETE FROM `sys_menu` WHERE `menu_id` BETWEEN 2700 AND 2724;
-- ============================================================

INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES (2700, '在线客服', 0, 9, 'chat', NULL, 1, 0, 'M', '0', '0', '', 'message', 1, NOW(), '客服会话与外部平台对接')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `path` = VALUES(`path`),
  `menu_type` = VALUES(`menu_type`), `visible` = VALUES(`visible`), `status` = VALUES(`status`);

INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES
(2701, '会话管理', 2700, 1, 'conversation', 'cms/chat/index',         1, 0, 'C', '0', '0', '', 'message', 1, NOW(), '客服会话与消息回复'),
(2702, '平台对接', 2700, 2, 'platform',     'cms/chatPlatform/index', 1, 0, 'C', '0', '0', '', 'link',    1, NOW(), '外部平台Webhook与回推配置'),
(2705, '会话列表', 2701, 1, '#', NULL, 1, 0, 'F', '0', '0', 'cms:chat:list',    '#', 1, NOW(), ''),
(2706, '会话查询', 2701, 2, '#', NULL, 1, 0, 'F', '0', '0', 'cms:chat:query',   '#', 1, NOW(), ''),
(2707, '客服回复', 2701, 3, '#', NULL, 1, 0, 'F', '0', '0', 'cms:chat:reply',   '#', 1, NOW(), ''),
(2708, '结束会话', 2701, 4, '#', NULL, 1, 0, 'F', '0', '0', 'cms:chat:close',   '#', 1, NOW(), ''),
(2709, '删除会话', 2701, 5, '#', NULL, 1, 0, 'F', '0', '0', 'cms:chat:remove',  '#', 1, NOW(), ''),
(2710, '平台列表', 2702, 1, '#', NULL, 1, 0, 'F', '0', '0', 'cms:chatPlatform:list',   '#', 1, NOW(), ''),
(2711, '平台查询', 2702, 2, '#', NULL, 1, 0, 'F', '0', '0', 'cms:chatPlatform:query',  '#', 1, NOW(), ''),
(2712, '平台新增', 2702, 3, '#', NULL, 1, 0, 'F', '0', '0', 'cms:chatPlatform:add',    '#', 1, NOW(), ''),
(2713, '平台修改', 2702, 4, '#', NULL, 1, 0, 'F', '0', '0', 'cms:chatPlatform:edit',   '#', 1, NOW(), ''),
(2714, '平台删除', 2702, 5, '#', NULL, 1, 0, 'F', '0', '0', 'cms:chatPlatform:remove', '#', 1, NOW(), ''),
(2715, '平台测试', 2702, 6, '#', NULL, 1, 0, 'F', '0', '0', 'cms:chatPlatform:test',   '#', 1, NOW(), ''),
(2716, '推送日志', 2702, 7, '#', NULL, 1, 0, 'F', '0', '0', 'cms:chatPlatform:log',    '#', 1, NOW(), '')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `parent_id` = VALUES(`parent_id`),
  `path` = VALUES(`path`), `component` = VALUES(`component`), `menu_type` = VALUES(`menu_type`),
  `perms` = VALUES(`perms`);

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, m.`menu_id`
FROM `sys_menu` m
WHERE m.`menu_id` BETWEEN 2700 AND 2724
  AND NOT EXISTS (
    SELECT 1 FROM (SELECT `menu_id` FROM `sys_role_menu` WHERE role_id = 1) rm
    WHERE rm.`menu_id` = m.`menu_id`
  );
