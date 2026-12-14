-- ============================================================
-- V10__mkt_member_menu.sql
-- ------------------------------------------------------------
-- 目的：
--   1. 新增「分销管理」目录及子菜单（分销商 / 佣金规则 / 佣金流水 / 提现管理）
--   2. 在「会员管理」下补「会员申请」菜单
--   3. 把现有「意见反馈」菜单改名为「预约申请」（复用，不新建）
--   4. 全部授权给超管角色（role_id=1）
--
-- 影响表：sys_menu、sys_role_menu
-- 可重复执行：是（固定 menu_id + ON DUPLICATE KEY UPDATE；授权带 NOT EXISTS）
--
-- 固定 menu_id 分配（避开已用的 2400-2412）：
--   2500 分销管理（M）
--     2501 分销商（C） → 2503 查询 / 2504 新增 / 2505 修改 / 2506 审核 / 2507 冻结
--     2502 佣金规则（C） → 2508 查询 / 2509 新增 / 2510 修改 / 2511 删除
--     2512 佣金流水（C） → 2513 查询
--     2514 提现管理（C） → 2515 查询 / 2516 审核 / 2517 打款
--     （分销商列表权限 mkt:distributor:list 用 2518）
--     （佣金规则列表权限 mkt:commissionRule:list 用 2519）
--   2520 会员申请（C，挂在会员管理 2293 下）→ 2521 查询 / 2522 审核
--
-- 回滚方式：
--   DELETE FROM `sys_role_menu` WHERE `menu_id` BETWEEN 2500 AND 2522;
--   DELETE FROM `sys_menu` WHERE `menu_id` BETWEEN 2500 AND 2522;
-- ============================================================


-- ============================================================
-- 1. 分销管理 目录
-- ============================================================
INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES (2500, '分销管理', 0, 8, 'mkt', NULL, 1, 0, 'M', '0', '0', '', 'money', 1, NOW(), '分销商/佣金/提现')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `path` = VALUES(`path`),
  `menu_type` = VALUES(`menu_type`), `status` = VALUES(`status`);


-- ============================================================
-- 2. 二级菜单
-- ============================================================
INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES
(2501, '分销商',   2500, 1, 'distributor',    'mkt/distributor/index',    1, 0, 'C', '0', '0', '', 'peoples', 1, NOW(), '分销商列表与审核'),
(2502, '佣金规则', 2500, 2, 'commissionRule', 'mkt/commissionRule/index', 1, 0, 'C', '0', '0', '', 'rate',    1, NOW(), '佣金比例配置'),
(2512, '佣金流水', 2500, 3, 'commissionLog',  'mkt/commissionLog/index',  1, 0, 'C', '0', '0', '', 'list',    1, NOW(), '佣金明细'),
(2514, '提现管理', 2500, 4, 'withdraw',       'mkt/withdraw/index',       1, 0, 'C', '0', '0', '', 'bank',    1, NOW(), '提现审核与打款')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `parent_id` = VALUES(`parent_id`),
  `path` = VALUES(`path`), `component` = VALUES(`component`), `menu_type` = VALUES(`menu_type`);


-- ============================================================
-- 3. 按钮权限
-- ============================================================
INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES
-- 分销商
(2518, '分销商列表', 2501, 0, '#', NULL, 1, 0, 'F', '0', '0', 'mkt:distributor:list',   '#', 1, NOW(), ''),
(2503, '分销商查询', 2501, 1, '#', NULL, 1, 0, 'F', '0', '0', 'mkt:distributor:query',  '#', 1, NOW(), ''),
(2506, '分销商审核', 2501, 2, '#', NULL, 1, 0, 'F', '0', '0', 'mkt:distributor:audit',  '#', 1, NOW(), ''),
(2507, '分销商冻结', 2501, 3, '#', NULL, 1, 0, 'F', '0', '0', 'mkt:distributor:status', '#', 1, NOW(), ''),
-- 佣金规则
(2519, '佣金规则列表', 2502, 0, '#', NULL, 1, 0, 'F', '0', '0', 'mkt:commissionRule:list',   '#', 1, NOW(), ''),
(2508, '佣金规则查询', 2502, 1, '#', NULL, 1, 0, 'F', '0', '0', 'mkt:commissionRule:query',  '#', 1, NOW(), ''),
(2509, '佣金规则新增', 2502, 2, '#', NULL, 1, 0, 'F', '0', '0', 'mkt:commissionRule:add',    '#', 1, NOW(), ''),
(2510, '佣金规则修改', 2502, 3, '#', NULL, 1, 0, 'F', '0', '0', 'mkt:commissionRule:edit',   '#', 1, NOW(), ''),
(2511, '佣金规则删除', 2502, 4, '#', NULL, 1, 0, 'F', '0', '0', 'mkt:commissionRule:remove', '#', 1, NOW(), ''),
-- 佣金流水
(2513, '佣金流水查询', 2512, 1, '#', NULL, 1, 0, 'F', '0', '0', 'mkt:commissionLog:list', '#', 1, NOW(), ''),
-- 提现
(2515, '提现查询', 2514, 1, '#', NULL, 1, 0, 'F', '0', '0', 'mkt:withdraw:list',  '#', 1, NOW(), ''),
(2516, '提现审核', 2514, 2, '#', NULL, 1, 0, 'F', '0', '0', 'mkt:withdraw:audit', '#', 1, NOW(), ''),
(2517, '提现打款', 2514, 3, '#', NULL, 1, 0, 'F', '0', '0', 'mkt:withdraw:pay',   '#', 1, NOW(), '')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `parent_id` = VALUES(`parent_id`),
  `perms` = VALUES(`perms`), `menu_type` = VALUES(`menu_type`);


-- ============================================================
-- 4. 会员管理下补「会员申请」（parent=2293 会员管理）
-- ============================================================
INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES
(2520, '会员申请',     2293, 9, 'memberApply', 'ums/memberApply/index', 1, 0, 'C', '0', '0', '', 'form', 1, NOW(), '企业/门店/代理申请'),
(2521, '会员申请查询', 2520, 1, '#', NULL, 1, 0, 'F', '0', '0', 'ums:memberApply:list',   '#', 1, NOW(), ''),
(2522, '会员申请审核', 2520, 2, '#', NULL, 1, 0, 'F', '0', '0', 'ums:memberApply:audit',  '#', 1, NOW(), '')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `parent_id` = VALUES(`parent_id`),
  `path` = VALUES(`path`), `component` = VALUES(`component`), `perms` = VALUES(`perms`);


-- ============================================================
-- 5. 意见反馈 → 改名为「预约申请」（复用现有菜单，不新建）
--    R5 复用优先：同一张表、同一套接口，只改展示名称
--    实测：该菜单 menu_id=2341，path=feedback，父级 2342（消息管理）
-- ============================================================
UPDATE `sys_menu` SET `menu_name` = '预约申请', `remark` = '预约/反馈统一入口（biz_type 区分）'
WHERE `menu_id` = 2341;

-- 兜底：若换了环境 id 不同，按 path/perms 匹配
UPDATE `sys_menu` SET `menu_name` = '预约申请', `remark` = '预约/反馈统一入口（biz_type 区分）'
WHERE `menu_type` = 'C' AND (`path` = 'feedback' OR `perms` = 'ums:feedback:list');


-- ============================================================
-- 6. 授权给超管角色（role_id = 1）
-- ============================================================
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, m.`menu_id`
FROM `sys_menu` m
WHERE m.`menu_id` BETWEEN 2500 AND 2522
  AND NOT EXISTS (
    SELECT 1 FROM (SELECT `menu_id` FROM `sys_role_menu` WHERE role_id = 1) rm
    WHERE rm.`menu_id` = m.`menu_id`
  );
