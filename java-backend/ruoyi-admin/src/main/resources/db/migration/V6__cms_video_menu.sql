-- ============================================================
-- V6__cms_video_menu.sql
-- ------------------------------------------------------------
-- 目的：
--   为「视频案例」域新增管理端菜单与按钮权限，并授权给超管角色（role_id=1）。
--   管理端菜单是后端动态下发，不插 sys_menu 页面就不显示（见 AGENTS.md §1）。
--
-- 影响表：sys_menu、sys_role_menu
-- 可重复执行：是
--   - 菜单用**固定 menu_id** + INSERT ... ON DUPLICATE KEY UPDATE
--     （比"先删后插"更安全：重复执行时 id 稳定，不会让 sys_role_menu 里的授权失效）
--   - 授权语句带 NOT EXISTS 判断
--
-- 菜单结构（固定 id，区间 2400-2410，避开现有最大 2352）：
--   2400 内容管理（M, parent_id=0, path=cms）
--     ├─ 2401 视频案例（C, path=videoCase, component=cms/videoCase/index）
--     │    2403 查询 / 2404 新增 / 2405 修改 / 2406 删除（F）
--     └─ 2402 视频系列（C, path=videoCategory, component=cms/videoCategory/index）
--          2407 查询 / 2408 新增 / 2409 修改 / 2410 删除（F）
--
-- 回滚方式：
--   DELETE FROM `sys_role_menu` WHERE `menu_id` BETWEEN 2400 AND 2410;
--   DELETE FROM `sys_menu` WHERE `menu_id` BETWEEN 2400 AND 2410;
-- ============================================================

-- 1) 一级目录：内容管理
INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES (2400, '内容管理', 0, 7, 'cms', NULL, 1, 0, 'M', '0', '0', '', 'documentation', 1, NOW(), '视频案例等内容域')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `path` = VALUES(`path`),
  `menu_type` = VALUES(`menu_type`), `visible` = VALUES(`visible`), `status` = VALUES(`status`);

-- 2) 二级菜单：视频案例
INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES (2401, '视频案例', 2400, 1, 'videoCase', 'cms/videoCase/index', 1, 0, 'C', '0', '0', '', 'video', 1, NOW(), '案例展示视频')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `parent_id` = VALUES(`parent_id`),
  `path` = VALUES(`path`), `component` = VALUES(`component`), `menu_type` = VALUES(`menu_type`);

-- 3) 二级菜单：视频系列
INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES (2402, '视频系列', 2400, 2, 'videoCategory', 'cms/videoCategory/index', 1, 0, 'C', '0', '0', '', 'tree', 1, NOW(), '视频案例分类')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `parent_id` = VALUES(`parent_id`),
  `path` = VALUES(`path`), `component` = VALUES(`component`), `menu_type` = VALUES(`menu_type`);

-- 4) 视频案例按钮权限
INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES
(2403, '视频案例查询', 2401, 1, '#', NULL, 1, 0, 'F', '0', '0', 'cms:videoCase:query',  '#', 1, NOW(), ''),
(2404, '视频案例新增', 2401, 2, '#', NULL, 1, 0, 'F', '0', '0', 'cms:videoCase:add',    '#', 1, NOW(), ''),
(2405, '视频案例修改', 2401, 3, '#', NULL, 1, 0, 'F', '0', '0', 'cms:videoCase:edit',   '#', 1, NOW(), ''),
(2406, '视频案例删除', 2401, 4, '#', NULL, 1, 0, 'F', '0', '0', 'cms:videoCase:remove', '#', 1, NOW(), '')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `parent_id` = VALUES(`parent_id`),
  `perms` = VALUES(`perms`), `menu_type` = VALUES(`menu_type`);

-- 5) 视频系列按钮权限
INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES
(2407, '视频系列查询', 2402, 1, '#', NULL, 1, 0, 'F', '0', '0', 'cms:videoCategory:query',  '#', 1, NOW(), ''),
(2408, '视频系列新增', 2402, 2, '#', NULL, 1, 0, 'F', '0', '0', 'cms:videoCategory:add',    '#', 1, NOW(), ''),
(2409, '视频系列修改', 2402, 3, '#', NULL, 1, 0, 'F', '0', '0', 'cms:videoCategory:edit',   '#', 1, NOW(), ''),
(2410, '视频系列删除', 2402, 4, '#', NULL, 1, 0, 'F', '0', '0', 'cms:videoCategory:remove', '#', 1, NOW(), '')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `parent_id` = VALUES(`parent_id`),
  `perms` = VALUES(`perms`), `menu_type` = VALUES(`menu_type`);

-- 6) 授权给超管角色（role_id = 1）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, m.`menu_id`
FROM `sys_menu` m
WHERE m.`menu_id` BETWEEN 2400 AND 2410
  AND NOT EXISTS (
    SELECT 1 FROM (SELECT `menu_id` FROM `sys_role_menu` WHERE role_id = 1) rm
    WHERE rm.`menu_id` = m.`menu_id`
  );
