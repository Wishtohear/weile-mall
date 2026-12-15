-- ============================================================
-- V26__member_wallet_balance.sql
-- ------------------------------------------------------------
-- 目的：
--   佣金转余额真实入账（docs/13 §三十）：
--   1. ums_member_account 新增 money_balance（钱包余额，decimal(12,2)）；
--   2. 新建 ums_member_balance_log（余额流水：收入/支出、变动后余额、类型、备注）；
--   3. 新增「余额流水」菜单（会员管理 2293 下）+ 列表权限码，授权超管。
--
-- 影响表：
--   ums_member_account（加 1 列）
--   ums_member_balance_log（新建）
--   sys_menu / sys_role_menu（菜单 2750-2751）
--
-- 可重复执行：是
--   - 加列先查 information_schema.columns
--   - 建表 CREATE TABLE IF NOT EXISTS
--   - 菜单固定 menu_id + ON DUPLICATE KEY UPDATE，授权带 NOT EXISTS
--
-- 回滚方式：
--   DELETE FROM `sys_role_menu` WHERE `menu_id` BETWEEN 2750 AND 2751;
--   DELETE FROM `sys_menu` WHERE `menu_id` BETWEEN 2750 AND 2751;
--   DROP TABLE IF EXISTS `ums_member_balance_log`;
--   ALTER TABLE `ums_member_account` DROP COLUMN `money_balance`;
-- ============================================================

-- ------------------------------------------------------------
-- 1. ums_member_account 新增 money_balance（钱包余额）
-- ------------------------------------------------------------
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'ums_member_account'
    AND column_name = 'money_balance'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `ums_member_account` ADD COLUMN `money_balance` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT ''钱包余额（元）''',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ------------------------------------------------------------
-- 2. ums_member_balance_log：会员余额流水
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `ums_member_balance_log` (
  `id`            bigint(20)    NOT NULL AUTO_INCREMENT,
  `member_id`     bigint(20)    NOT NULL              COMMENT '会员id',
  `amount`        decimal(12,2) NOT NULL              COMMENT '变动金额（正数收入、负数支出）',
  `balance_after` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT '变动后余额',
  `type`          int(1)        NOT NULL DEFAULT 1    COMMENT '类型：1佣金转入 2其他支出',
  `remark`        varchar(255)  NULL DEFAULT NULL     COMMENT '备注',
  `create_time`   datetime(3)   NULL DEFAULT NULL     COMMENT '变动时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_member_time` (`member_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='会员余额流水';

-- ------------------------------------------------------------
-- 3. 菜单：余额流水（2293 会员管理 → 余额流水）
-- ------------------------------------------------------------
INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES
(2750, '余额流水', 2293, 16, 'balanceLog', 'ums/balanceLog/index', 1, 0, 'C', '0', '0', '', 'money', 1, NOW(), '会员余额流水'),
(2751, '余额流水列表', 2750, 1, '#', NULL, 1, 0, 'F', '0', '0', 'ums:balanceLog:list', '#', 1, NOW(), '')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `parent_id` = VALUES(`parent_id`),
  `path` = VALUES(`path`), `component` = VALUES(`component`), `menu_type` = VALUES(`menu_type`),
  `perms` = VALUES(`perms`);

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, m.`menu_id`
FROM `sys_menu` m
WHERE m.`menu_id` BETWEEN 2750 AND 2751
  AND NOT EXISTS (
    SELECT 1 FROM (SELECT `menu_id` FROM `sys_role_menu` WHERE role_id = 1) rm
    WHERE rm.`menu_id` = m.`menu_id`
  );
