-- ============================================================
-- V16__cms_vr_menu.sql
-- ------------------------------------------------------------
-- 目的：
--   为「VR 演示厅」管理端新增菜单与按钮权限，并授权超管角色（role_id=1）。
--   菜单固定 menu_id 区间 2600-2624，避免自增 id 漂移导致授权失效。
--
-- 影响表：sys_menu、sys_role_menu
-- 可重复执行：是（固定 menu_id + ON DUPLICATE KEY UPDATE；授权带 NOT EXISTS）
--
-- 菜单结构：
--   2600 VR演示厅（M, parent_id=0, path=vr）
--     ├─ 2601 VR场景（C, path=scene, component=cms/vr/scene/index）
--     │    2605 list / 2606 query / 2607 add / 2608 edit / 2609 remove
--     ├─ 2602 VR材质（C, path=material, component=cms/vr/material/index）
--     │    2610 list / 2611 query / 2612 add / 2613 edit / 2614 remove
--     ├─ 2603 VR户型（C, path=space, component=cms/vr/space/index）
--     │    2615 list / 2616 query / 2617 add / 2618 edit / 2619 remove
--     └─ 2604 VR筛选（C, path=filter, component=cms/vr/filter/index）
--          2620 list / 2621 query / 2622 add / 2623 edit / 2624 remove
--
-- 回滚方式：
--   DELETE FROM `sys_role_menu` WHERE `menu_id` BETWEEN 2600 AND 2624;
--   DELETE FROM `sys_menu` WHERE `menu_id` BETWEEN 2600 AND 2624;
-- ============================================================

-- 1) 一级目录：VR演示厅
INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES (2600, 'VR演示厅', 0, 8, 'vr', NULL, 1, 0, 'M', '0', '0', '', 'eye-open', 1, NOW(), 'VR 演示厅素材与筛选管理')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `path` = VALUES(`path`),
  `menu_type` = VALUES(`menu_type`), `visible` = VALUES(`visible`), `status` = VALUES(`status`);

-- 2) 二级菜单：VR场景 / VR材质 / VR户型 / VR筛选
INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES
(2601, 'VR场景', 2600, 1, 'scene',    'cms/vr/scene/index',    1, 0, 'C', '0', '0', '', 'picture', 1, NOW(), 'VR 主画布场景与标签'),
(2602, 'VR材质', 2600, 2, 'material', 'cms/vr/material/index', 1, 0, 'C', '0', '0', '', 'color',   1, NOW(), 'VR 材质/色卡'),
(2603, 'VR户型', 2600, 3, 'space',    'cms/vr/space/index',    1, 0, 'C', '0', '0', '', 'home',    1, NOW(), 'VR 户型/空间'),
(2604, 'VR筛选', 2600, 4, 'filter',   'cms/vr/filter/index',   1, 0, 'C', '0', '0', '', 'list',    1, NOW(), 'VR 筛选维度')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `parent_id` = VALUES(`parent_id`),
  `path` = VALUES(`path`), `component` = VALUES(`component`), `menu_type` = VALUES(`menu_type`);

-- 3) 按钮权限（4 模块 × 5 权限）
INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES
(2605, 'VR场景列表', 2601, 1, '#', NULL, 1, 0, 'F', '0', '0', 'cms:vrScene:list',    '#', 1, NOW(), ''),
(2606, 'VR场景查询', 2601, 2, '#', NULL, 1, 0, 'F', '0', '0', 'cms:vrScene:query',   '#', 1, NOW(), ''),
(2607, 'VR场景新增', 2601, 3, '#', NULL, 1, 0, 'F', '0', '0', 'cms:vrScene:add',     '#', 1, NOW(), ''),
(2608, 'VR场景修改', 2601, 4, '#', NULL, 1, 0, 'F', '0', '0', 'cms:vrScene:edit',    '#', 1, NOW(), ''),
(2609, 'VR场景删除', 2601, 5, '#', NULL, 1, 0, 'F', '0', '0', 'cms:vrScene:remove',  '#', 1, NOW(), ''),
(2610, 'VR材质列表', 2602, 1, '#', NULL, 1, 0, 'F', '0', '0', 'cms:vrMaterial:list',   '#', 1, NOW(), ''),
(2611, 'VR材质查询', 2602, 2, '#', NULL, 1, 0, 'F', '0', '0', 'cms:vrMaterial:query',  '#', 1, NOW(), ''),
(2612, 'VR材质新增', 2602, 3, '#', NULL, 1, 0, 'F', '0', '0', 'cms:vrMaterial:add',    '#', 1, NOW(), ''),
(2613, 'VR材质修改', 2602, 4, '#', NULL, 1, 0, 'F', '0', '0', 'cms:vrMaterial:edit',   '#', 1, NOW(), ''),
(2614, 'VR材质删除', 2602, 5, '#', NULL, 1, 0, 'F', '0', '0', 'cms:vrMaterial:remove', '#', 1, NOW(), ''),
(2615, 'VR户型列表', 2603, 1, '#', NULL, 1, 0, 'F', '0', '0', 'cms:vrSpace:list',   '#', 1, NOW(), ''),
(2616, 'VR户型查询', 2603, 2, '#', NULL, 1, 0, 'F', '0', '0', 'cms:vrSpace:query',  '#', 1, NOW(), ''),
(2617, 'VR户型新增', 2603, 3, '#', NULL, 1, 0, 'F', '0', '0', 'cms:vrSpace:add',    '#', 1, NOW(), ''),
(2618, 'VR户型修改', 2603, 4, '#', NULL, 1, 0, 'F', '0', '0', 'cms:vrSpace:edit',   '#', 1, NOW(), ''),
(2619, 'VR户型删除', 2603, 5, '#', NULL, 1, 0, 'F', '0', '0', 'cms:vrSpace:remove', '#', 1, NOW(), ''),
(2620, 'VR筛选列表', 2604, 1, '#', NULL, 1, 0, 'F', '0', '0', 'cms:vrFilter:list',   '#', 1, NOW(), ''),
(2621, 'VR筛选查询', 2604, 2, '#', NULL, 1, 0, 'F', '0', '0', 'cms:vrFilter:query',  '#', 1, NOW(), ''),
(2622, 'VR筛选新增', 2604, 3, '#', NULL, 1, 0, 'F', '0', '0', 'cms:vrFilter:add',    '#', 1, NOW(), ''),
(2623, 'VR筛选修改', 2604, 4, '#', NULL, 1, 0, 'F', '0', '0', 'cms:vrFilter:edit',   '#', 1, NOW(), ''),
(2624, 'VR筛选删除', 2604, 5, '#', NULL, 1, 0, 'F', '0', '0', 'cms:vrFilter:remove', '#', 1, NOW(), '')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `parent_id` = VALUES(`parent_id`),
  `perms` = VALUES(`perms`), `menu_type` = VALUES(`menu_type`);

-- 4) 授权给超管角色（role_id = 1）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, m.`menu_id`
FROM `sys_menu` m
WHERE m.`menu_id` BETWEEN 2600 AND 2624
  AND NOT EXISTS (
    SELECT 1 FROM (SELECT `menu_id` FROM `sys_role_menu` WHERE role_id = 1) rm
    WHERE rm.`menu_id` = m.`menu_id`
  );
