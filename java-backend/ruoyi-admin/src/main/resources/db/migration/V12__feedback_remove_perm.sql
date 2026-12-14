-- ============================================================
-- V12__feedback_remove_perm.sql
-- ------------------------------------------------------------
-- 目的：
--   补 ums:feedback:remove 权限码。
--   FeedbackController 的 DELETE /ums/feedback/{id} 有 @PreAuthorize('ums:feedback:remove')，
--   但 sys_menu 里没有该权限码 → 即使超管之外的授权角色也 403。
--
-- 影响表：sys_menu、sys_role_menu
-- 可重复执行：是
--
-- 回滚方式：
--   DELETE FROM `sys_role_menu` WHERE `menu_id` = 2531;
--   DELETE FROM `sys_menu` WHERE `menu_id` = 2531;
-- ============================================================

INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES (2531, '预约删除', 2341, 2, '#', NULL, 1, 0, 'F', '0', '0', 'ums:feedback:remove', '#', 1, NOW(), '')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `parent_id` = VALUES(`parent_id`),
  `perms` = VALUES(`perms`), `menu_type` = VALUES(`menu_type`);

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, 2531
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM (SELECT `menu_id` FROM `sys_role_menu` WHERE role_id = 1) rm
  WHERE rm.`menu_id` = 2531
);
