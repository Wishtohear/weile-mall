-- ============================================================
-- V35__share_log_page_menu.sql
-- ------------------------------------------------------------
-- 目的：
--   1) 分享记录管理端页面（component: mkt/shareLog/index）的菜单入口；
--   2) 把 V34 插入的两个按钮权限（2780 查询 / 2781 导出）挂到该页面下，形成「菜单 → 按钮」层级；
--   3) 补管理端视频上传端点 /oss/uploadVideo 的权限码 system:oss:upload（挂 系统工具）。
--
-- 说明：
--   - 页面菜单 2790 不再重复声明 perms，列表/导出的权限码保持在 2780/2781 上，避免同一权限码出现两次；
--     因此非超管角色需同时勾选 2790 + 2780 + 2781。
--
-- 影响表：sys_menu / sys_role_menu
-- 可重复执行：是（固定 menu_id + ON DUPLICATE KEY UPDATE，授权带 NOT EXISTS）
--
-- 回滚方式：
--   UPDATE `sys_menu` SET `parent_id` = 2500 WHERE `menu_id` IN (2780, 2781);
--   DELETE FROM `sys_role_menu` WHERE `menu_id` IN (2790, 2792);
--   DELETE FROM `sys_menu` WHERE `menu_id` IN (2790, 2792);
-- ============================================================


INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES
(2790, '分享记录', 2500, 20, 'shareLog', 'mkt/shareLog/index', 1, 0, 'C', '0', '0', '', 'documentation', 1, NOW(), '分享埋点记录查询页（只读）'),
(2792, '对象存储上传', 3, 90, '', '', 1, 0, 'F', '0', '0', 'system:oss:upload', '#', 1, NOW(), '管理端视频上传 /oss/uploadVideo')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `parent_id` = VALUES(`parent_id`),
  `order_num` = VALUES(`order_num`), `path` = VALUES(`path`), `component` = VALUES(`component`),
  `menu_type` = VALUES(`menu_type`), `perms` = VALUES(`perms`), `icon` = VALUES(`icon`),
  `remark` = VALUES(`remark`);

-- 把 V34 的两个按钮权限挂到分享记录页面下
UPDATE `sys_menu` SET `parent_id` = 2790 WHERE `menu_id` IN (2780, 2781);

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, m.`menu_id`
FROM `sys_menu` m
WHERE m.`menu_id` IN (2780, 2781, 2790, 2792)
  AND NOT EXISTS (
    SELECT 1 FROM (SELECT `menu_id` FROM `sys_role_menu` WHERE role_id = 1) rm
    WHERE rm.`menu_id` = m.`menu_id`
  );
