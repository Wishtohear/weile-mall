-- ============================================================
-- V17__admin_permission_gap.sql
-- ------------------------------------------------------------
-- 目的：
--   补齐管理端 Controller 中 @PreAuthorize 引用、但 sys_menu 缺失的权限码，
--   避免非超管角色即使被授予菜单/按钮仍 403（超管 admin 拥有 *:*:* 看不出问题）。
--
--   覆盖缺口（均为存量代码中 Controller 已写死的 @PreAuthorize 权限码）：
--     - oms:order:note:add                          → 挂 2294 订单列表
--     - pms:omsWechatPaymentHistory:{list,query,add,edit,remove,export} → 挂 2330 订单管理
--     - ums:memberCart:{query,add,edit,remove,export}                   → 挂 2335 购物车列表
--     - ums:memberLogininfor:{query,edit,remove,export}                 → 挂 2339 登录管理
--     - aws:systemStatistics:{query,add,edit,remove,export}             → 挂 2340 数据统计
--     - oms:aftersaleItem:{list,query,add,edit,remove,export}           → 挂 2318 售后管理
--     - act:integralHistory:{list,query,add,edit,remove,export}         → 挂 2345 营销管理
--     - ums:memberAccount:{list,query,add,edit,remove,export}           → 挂 2293 会员管理
--
--   说明：sys_menu 里原本已有：
--     oms:order:list/query/add/edit/remove/export/delivery/log（2294 子项）
--     ums:memberCart:list（2335）、ums:memberLogininfor:list（2339）、
--     aws:systemStatistics:list（2340），本脚本只补缺的。
--
-- 影响表：sys_menu、sys_role_menu
-- 可重复执行：是（固定 menu_id + ON DUPLICATE KEY UPDATE；授权带 NOT EXISTS）
--
-- 回滚方式：
--   DELETE FROM `sys_role_menu` WHERE `menu_id` BETWEEN 2630 AND 2668;
--   DELETE FROM `sys_menu` WHERE `menu_id` BETWEEN 2630 AND 2668;
-- ============================================================

INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES
(2630, '订单平台备注', 2294, 8, '#', NULL, 1, 0, 'F', '0', '0', 'oms:order:note:add', '#', 1, NOW(), ''),
-- 微信支付记录（pms:omsWechatPaymentHistory:*）
(2631, '微信支付记录列表', 2330, 10, '#', NULL, 1, 0, 'F', '0', '0', 'pms:omsWechatPaymentHistory:list',   '#', 1, NOW(), ''),
(2632, '微信支付记录查询', 2330, 11, '#', NULL, 1, 0, 'F', '0', '0', 'pms:omsWechatPaymentHistory:query',  '#', 1, NOW(), ''),
(2633, '微信支付记录新增', 2330, 12, '#', NULL, 1, 0, 'F', '0', '0', 'pms:omsWechatPaymentHistory:add',    '#', 1, NOW(), ''),
(2634, '微信支付记录修改', 2330, 13, '#', NULL, 1, 0, 'F', '0', '0', 'pms:omsWechatPaymentHistory:edit',   '#', 1, NOW(), ''),
(2635, '微信支付记录删除', 2330, 14, '#', NULL, 1, 0, 'F', '0', '0', 'pms:omsWechatPaymentHistory:remove', '#', 1, NOW(), ''),
(2636, '微信支付记录导出', 2330, 15, '#', NULL, 1, 0, 'F', '0', '0', 'pms:omsWechatPaymentHistory:export', '#', 1, NOW(), ''),
-- 购物车（ums:memberCart:*，list 已有）
(2637, '购物车查询', 2335, 1, '#', NULL, 1, 0, 'F', '0', '0', 'ums:memberCart:query',  '#', 1, NOW(), ''),
(2638, '购物车新增', 2335, 2, '#', NULL, 1, 0, 'F', '0', '0', 'ums:memberCart:add',    '#', 1, NOW(), ''),
(2639, '购物车修改', 2335, 3, '#', NULL, 1, 0, 'F', '0', '0', 'ums:memberCart:edit',   '#', 1, NOW(), ''),
(2640, '购物车删除', 2335, 4, '#', NULL, 1, 0, 'F', '0', '0', 'ums:memberCart:remove', '#', 1, NOW(), ''),
(2641, '购物车导出', 2335, 5, '#', NULL, 1, 0, 'F', '0', '0', 'ums:memberCart:export', '#', 1, NOW(), ''),
-- 会员登录管理（ums:memberLogininfor:*，list 已有）
(2642, '登录管理查询', 2339, 1, '#', NULL, 1, 0, 'F', '0', '0', 'ums:memberLogininfor:query',  '#', 1, NOW(), ''),
(2643, '登录管理修改', 2339, 2, '#', NULL, 1, 0, 'F', '0', '0', 'ums:memberLogininfor:edit',   '#', 1, NOW(), ''),
(2644, '登录管理删除', 2339, 3, '#', NULL, 1, 0, 'F', '0', '0', 'ums:memberLogininfor:remove', '#', 1, NOW(), ''),
(2645, '登录管理导出', 2339, 4, '#', NULL, 1, 0, 'F', '0', '0', 'ums:memberLogininfor:export', '#', 1, NOW(), ''),
-- 数据统计（aws:systemStatistics:*，list 已有）
(2646, '数据统计查询', 2340, 1, '#', NULL, 1, 0, 'F', '0', '0', 'aws:systemStatistics:query',  '#', 1, NOW(), ''),
(2647, '数据统计新增', 2340, 2, '#', NULL, 1, 0, 'F', '0', '0', 'aws:systemStatistics:add',    '#', 1, NOW(), ''),
(2648, '数据统计修改', 2340, 3, '#', NULL, 1, 0, 'F', '0', '0', 'aws:systemStatistics:edit',   '#', 1, NOW(), ''),
(2649, '数据统计删除', 2340, 4, '#', NULL, 1, 0, 'F', '0', '0', 'aws:systemStatistics:remove', '#', 1, NOW(), ''),
(2650, '数据统计导出', 2340, 5, '#', NULL, 1, 0, 'F', '0', '0', 'aws:systemStatistics:export', '#', 1, NOW(), ''),
-- 售后明细（oms:aftersaleItem:*）
(2651, '售后明细列表', 2318, 10, '#', NULL, 1, 0, 'F', '0', '0', 'oms:aftersaleItem:list',   '#', 1, NOW(), ''),
(2652, '售后明细查询', 2318, 11, '#', NULL, 1, 0, 'F', '0', '0', 'oms:aftersaleItem:query',  '#', 1, NOW(), ''),
(2653, '售后明细新增', 2318, 12, '#', NULL, 1, 0, 'F', '0', '0', 'oms:aftersaleItem:add',    '#', 1, NOW(), ''),
(2654, '售后明细修改', 2318, 13, '#', NULL, 1, 0, 'F', '0', '0', 'oms:aftersaleItem:edit',   '#', 1, NOW(), ''),
(2655, '售后明细删除', 2318, 14, '#', NULL, 1, 0, 'F', '0', '0', 'oms:aftersaleItem:remove', '#', 1, NOW(), ''),
(2656, '售后明细导出', 2318, 15, '#', NULL, 1, 0, 'F', '0', '0', 'oms:aftersaleItem:export', '#', 1, NOW(), ''),
-- 积分流水（act:integralHistory:*）
(2657, '积分流水列表', 2345, 10, '#', NULL, 1, 0, 'F', '0', '0', 'act:integralHistory:list',   '#', 1, NOW(), ''),
(2658, '积分流水查询', 2345, 11, '#', NULL, 1, 0, 'F', '0', '0', 'act:integralHistory:query',  '#', 1, NOW(), ''),
(2659, '积分流水新增', 2345, 12, '#', NULL, 1, 0, 'F', '0', '0', 'act:integralHistory:add',    '#', 1, NOW(), ''),
(2660, '积分流水修改', 2345, 13, '#', NULL, 1, 0, 'F', '0', '0', 'act:integralHistory:edit',   '#', 1, NOW(), ''),
(2661, '积分流水删除', 2345, 14, '#', NULL, 1, 0, 'F', '0', '0', 'act:integralHistory:remove', '#', 1, NOW(), ''),
(2662, '积分流水导出', 2345, 15, '#', NULL, 1, 0, 'F', '0', '0', 'act:integralHistory:export', '#', 1, NOW(), ''),
-- 会员账户（ums:memberAccount:*）
(2663, '会员账户列表', 2293, 10, '#', NULL, 1, 0, 'F', '0', '0', 'ums:memberAccount:list',   '#', 1, NOW(), ''),
(2664, '会员账户查询', 2293, 11, '#', NULL, 1, 0, 'F', '0', '0', 'ums:memberAccount:query',  '#', 1, NOW(), ''),
(2665, '会员账户新增', 2293, 12, '#', NULL, 1, 0, 'F', '0', '0', 'ums:memberAccount:add',    '#', 1, NOW(), ''),
(2666, '会员账户修改', 2293, 13, '#', NULL, 1, 0, 'F', '0', '0', 'ums:memberAccount:edit',   '#', 1, NOW(), ''),
(2667, '会员账户删除', 2293, 14, '#', NULL, 1, 0, 'F', '0', '0', 'ums:memberAccount:remove', '#', 1, NOW(), ''),
(2668, '会员账户导出', 2293, 15, '#', NULL, 1, 0, 'F', '0', '0', 'ums:memberAccount:export', '#', 1, NOW(), '')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `parent_id` = VALUES(`parent_id`),
  `perms` = VALUES(`perms`), `menu_type` = VALUES(`menu_type`);

-- 授权给超管角色（role_id = 1）
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, m.`menu_id`
FROM `sys_menu` m
WHERE m.`menu_id` BETWEEN 2630 AND 2668
  AND NOT EXISTS (
    SELECT 1 FROM (SELECT `menu_id` FROM `sys_role_menu` WHERE role_id = 1) rm
    WHERE rm.`menu_id` = m.`menu_id`
  );
