-- ============================================================
-- V11__feedback_edit_perm.sql
-- ------------------------------------------------------------
-- 目的：
--   补齐「预约申请 / 意见反馈」的处理权限码。
--
--   背景：
--   1. FeedbackController 的 /mark/update 与 /handle/status/change 原本**没有 @PreAuthorize**，
--      接口裸奔，任何登录用户都能改反馈状态。本批补上注解。
--   2. 但 sys_menu 里只有 ums:feedback:list 与 ums:feedback:remove，
--      没有 ums:feedback:edit。若不补，连超管角色也会 403。
--
-- 影响表：sys_menu、sys_role_menu
-- 可重复执行：是（固定 menu_id + ON DUPLICATE KEY UPDATE；授权带 NOT EXISTS）
--
-- 回滚方式：
--   DELETE FROM `sys_role_menu` WHERE `menu_id` = 2530;
--   DELETE FROM `sys_menu` WHERE `menu_id` = 2530;
-- ============================================================

INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES (2530, '预约处理', 2341, 1, '#', NULL, 1, 0, 'F', '0', '0', 'ums:feedback:edit', '#', 1, NOW(),
        '预约/反馈的处理状态与备注修改')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `parent_id` = VALUES(`parent_id`),
  `perms` = VALUES(`perms`), `menu_type` = VALUES(`menu_type`);

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, 2530
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM (SELECT `menu_id` FROM `sys_role_menu` WHERE role_id = 1) rm
  WHERE rm.`menu_id` = 2530
);
