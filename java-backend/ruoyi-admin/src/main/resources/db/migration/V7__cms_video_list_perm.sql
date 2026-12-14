-- ============================================================
-- V7__cms_video_list_perm.sql
-- ------------------------------------------------------------
-- 目的：
--   补齐视频域的「列表查询」按钮权限码。
--
--   背景：V6 只为视频案例/视频系列插入了 query/add/edit/remove 四个按钮码，
--   但管理端 Controller 的 list 方法用的是 cms:videoCase:list / cms:videoCategory:list。
--   超管（admin）拥有 `*:*:*` 所以看不出问题；一旦把菜单授权给非超管角色，
--   该角色进列表页就会 403。此脚本补齐缺失的两个权限码。
--
-- 影响表：sys_menu、sys_role_menu
-- 可重复执行：是（固定 menu_id + ON DUPLICATE KEY UPDATE；授权带 NOT EXISTS）
--
-- 回滚方式：
--   DELETE FROM `sys_role_menu` WHERE `menu_id` IN (2411, 2412);
--   DELETE FROM `sys_menu` WHERE `menu_id` IN (2411, 2412);
-- ============================================================

INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES
(2411, '视频案例列表', 2401, 0, '#', NULL, 1, 0, 'F', '0', '0', 'cms:videoCase:list',     '#', 1, NOW(), ''),
(2412, '视频系列列表', 2402, 0, '#', NULL, 1, 0, 'F', '0', '0', 'cms:videoCategory:list', '#', 1, NOW(), '')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `parent_id` = VALUES(`parent_id`),
  `perms` = VALUES(`perms`), `menu_type` = VALUES(`menu_type`);

-- 授权给超管角色（role_id = 1）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, m.`menu_id`
FROM `sys_menu` m
WHERE m.`menu_id` IN (2411, 2412)
  AND NOT EXISTS (
    SELECT 1 FROM (SELECT `menu_id` FROM `sys_role_menu` WHERE role_id = 1) rm
    WHERE rm.`menu_id` = m.`menu_id`
  );
