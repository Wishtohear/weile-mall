-- ============================================================
-- V34__share_log_permission.sql
-- ------------------------------------------------------------
-- 目的：
--   新增分享记录管理端查询接口（ShareLogController，/mkt/shareLog/list|export）所需的权限码，
--   避免非超管角色授权后仍 403。
--   说明：本批次只补后端接口，暂无管理端页面，所以只插 F（按钮/接口）权限，不插 C 菜单。
--
-- 影响表：sys_menu / sys_role_menu
-- 可重复执行：是（固定 menu_id + ON DUPLICATE KEY UPDATE，授权带 NOT EXISTS）
--
-- 回滚方式：
--   DELETE FROM `sys_role_menu` WHERE `menu_id` IN (2780, 2781);
--   DELETE FROM `sys_menu` WHERE `menu_id` IN (2780, 2781);
-- ============================================================


INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES
(2780, '分享记录查询', 2500, 20, '', '', 1, 0, 'F', '0', '0', 'mkt:shareLog:list', '#', 1, NOW(), '分享记录列表接口'),
(2781, '分享记录导出', 2500, 21, '', '', 1, 0, 'F', '0', '0', 'mkt:shareLog:export', '#', 1, NOW(), '分享记录导出接口')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `parent_id` = VALUES(`parent_id`),
  `order_num` = VALUES(`order_num`), `perms` = VALUES(`perms`), `remark` = VALUES(`remark`);

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, m.`menu_id`
FROM `sys_menu` m
WHERE m.`menu_id` IN (2780, 2781)
  AND NOT EXISTS (
    SELECT 1 FROM (SELECT `menu_id` FROM `sys_role_menu` WHERE role_id = 1) rm
    WHERE rm.`menu_id` = m.`menu_id`
  );
