-- ============================================================
-- V20261214_01__coupon_permission.sql
-- ------------------------------------------------------------
-- 目的：
--   补齐用户领券记录（act/memberCoupon）相关的按钮权限码。
--   背景：MemberCouponController 原本无 @PreAuthorize（接口裸奔），
--   本次改造补上注解后，需要在 sys_menu 补齐对应权限码，
--   否则即使 root 角色也会因 hasPermi 失败而 403。
--
-- 影响表：sys_menu
-- 可重复执行：是（先按 perms 删除再插入）
-- 回滚方式：
--   DELETE FROM sys_menu WHERE perms IN
--     ('act:memberCoupon:add','act:memberCoupon:edit','act:memberCoupon:remove');
-- ============================================================

-- 1) 清理可能存在的同权限码记录，保证可重复执行
DELETE FROM `sys_menu`
WHERE `perms` IN ('act:memberCoupon:add', 'act:memberCoupon:edit', 'act:memberCoupon:remove');

-- 2) 新增按钮权限（menu_type='F'，父菜单 2348 = 营销管理/优惠券）
INSERT INTO `sys_menu`
(`menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES
('领券记录新增', 2348, 2, '', NULL, 1, 0, 'F', '0', '0', 'act:memberCoupon:add',    '#', 1, NOW(), ''),
('领券记录修改', 2348, 3, '', NULL, 1, 0, 'F', '0', '0', 'act:memberCoupon:edit',   '#', 1, NOW(), ''),
('领券记录删除', 2348, 4, '', NULL, 1, 0, 'F', '0', '0', 'act:memberCoupon:remove', '#', 1, NOW(), '');

-- 3) 授权给超管角色（role_id = 1）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, `menu_id`
FROM `sys_menu`
WHERE `perms` IN ('act:memberCoupon:add', 'act:memberCoupon:edit', 'act:memberCoupon:remove')
  AND NOT EXISTS (
    SELECT 1 FROM `sys_role_menu` rm
    WHERE rm.role_id = 1 AND rm.menu_id = `sys_menu`.`menu_id`
  );
