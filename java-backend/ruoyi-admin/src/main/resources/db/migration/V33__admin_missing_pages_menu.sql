-- ============================================================
-- V33__admin_missing_pages_menu.sql
-- ------------------------------------------------------------
-- 目的：
--   补齐管理端两个「有后端接口、无菜单入口」的页面（本轮不新增/修改 Java）：
--     1. 会员点数维护   → ums/memberAccount/index（复用 MemberAccountController CRUD）
--     2. 积分流水       → act/integralHistory/index（复用 IntegralHistoryController）
--
--   权限码已在 V17 预置，无需重复插入：
--     ums:memberAccount:{list,query,add,edit,remove,export}（菜单 2663-2668，挂 2293 会员管理）
--     act:integralHistory:{list,query,add,edit,remove,export}（菜单 2657-2662，挂 2345 营销管理）
--   本脚本只补 C 类型菜单（页面入口），菜单 id 用固定值 2760 / 2770（2760-2779 未被占用）。
--
-- 影响表：sys_menu / sys_role_menu
-- 可重复执行：是（固定 menu_id + ON DUPLICATE KEY UPDATE，授权带 NOT EXISTS）
--
-- 回滚方式：
--   DELETE FROM `sys_role_menu` WHERE `menu_id` IN (2760, 2770);
--   DELETE FROM `sys_menu` WHERE `menu_id` IN (2760, 2770);
-- ============================================================


INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES
(2760, '点数维护', 2293, 17, 'memberAccount', 'ums/memberAccount/index', 1, 0, 'C', '0', '0', '', 'star', 1, NOW(), '会员点数维护（已用/累计/可用点数）'),
(2770, '积分流水', 2345, 16, 'integralHistory', 'act/integralHistory/index', 1, 0, 'C', '0', '0', '', 'money', 1, NOW(), '会员积分变动流水')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `parent_id` = VALUES(`parent_id`),
  `order_num` = VALUES(`order_num`), `path` = VALUES(`path`), `component` = VALUES(`component`),
  `menu_type` = VALUES(`menu_type`), `remark` = VALUES(`remark`);

-- 授权给超管角色（role_id = 1）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, m.`menu_id`
FROM `sys_menu` m
WHERE m.`menu_id` IN (2760, 2770)
  AND NOT EXISTS (
    SELECT 1 FROM (SELECT `menu_id` FROM `sys_role_menu` WHERE role_id = 1) rm
    WHERE rm.`menu_id` = m.`menu_id`
  );
