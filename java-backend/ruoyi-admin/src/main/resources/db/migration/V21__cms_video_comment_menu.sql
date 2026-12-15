-- ============================================================
-- V21__cms_video_comment_menu.sql
-- ------------------------------------------------------------
-- 目的：
--   为管理端新增「视频评论」菜单与按钮权限（挂在 2400 内容管理下），授权超管角色。
--   固定 menu_id 区间 2730-2740。
--
-- 影响表：sys_menu、sys_role_menu
-- 可重复执行：是（固定 menu_id + ON DUPLICATE KEY UPDATE；授权带 NOT EXISTS）
--
-- 菜单结构：
--   2730 视频评论（C, parent_id=2400, path=videoComment, component=cms/videoComment/index）
--     2731 list / 2732 query / 2733 audit / 2734 remove
--
-- 回滚方式：
--   DELETE FROM `sys_role_menu` WHERE `menu_id` BETWEEN 2730 AND 2740;
--   DELETE FROM `sys_menu` WHERE `menu_id` BETWEEN 2730 AND 2740;
-- ============================================================

INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES
(2730, '视频评论', 2400, 3, 'videoComment', 'cms/videoComment/index', 1, 0, 'C', '0', '0', '', 'message', 1, NOW(), '视频评论审核与管理'),
(2731, '视频评论列表', 2730, 1, '#', NULL, 1, 0, 'F', '0', '0', 'cms:videoComment:list',   '#', 1, NOW(), ''),
(2732, '视频评论查询', 2730, 2, '#', NULL, 1, 0, 'F', '0', '0', 'cms:videoComment:query',  '#', 1, NOW(), ''),
(2733, '视频评论审核', 2730, 3, '#', NULL, 1, 0, 'F', '0', '0', 'cms:videoComment:audit',  '#', 1, NOW(), ''),
(2734, '视频评论删除', 2730, 4, '#', NULL, 1, 0, 'F', '0', '0', 'cms:videoComment:remove', '#', 1, NOW(), '')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `parent_id` = VALUES(`parent_id`),
  `path` = VALUES(`path`), `component` = VALUES(`component`), `menu_type` = VALUES(`menu_type`),
  `perms` = VALUES(`perms`);

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, m.`menu_id`
FROM `sys_menu` m
WHERE m.`menu_id` BETWEEN 2730 AND 2740
  AND NOT EXISTS (
    SELECT 1 FROM (SELECT `menu_id` FROM `sys_role_menu` WHERE role_id = 1) rm
    WHERE rm.`menu_id` = m.`menu_id`
  );
