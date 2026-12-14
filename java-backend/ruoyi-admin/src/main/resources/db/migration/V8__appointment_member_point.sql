-- ============================================================
-- V8__appointment_member_point.sql
-- ------------------------------------------------------------
-- 目的：
--   落地 S2 任务 2.7 / 2.8 / 2.9 的数据层：
--   1. ums_feedback 加字段，支撑「预约申请 / 会员申请」（复用现有反馈表）
--   2. ums_member_account 加点数字段（与积分是两套账本）
--   3. 新建 ums_member_favorite（商品/视频/产品介绍统一收藏）
--   4. 新建 ums_member_apply（企业会员/门店会员/成为代理申请）
--
-- 影响表：
--   ums_feedback         （ALTER ADD COLUMN，逐列判存在）
--   ums_member_account   （ALTER ADD COLUMN，逐列判存在）
--   ums_member_favorite  （CREATE TABLE IF NOT EXISTS）
--   ums_member_apply     （CREATE TABLE IF NOT EXISTS）
--
-- 可重复执行：是
--   - ALTER 前逐列查 information_schema.columns
--   - 索引前查 information_schema.statistics
--   - 建表用 CREATE TABLE IF NOT EXISTS
--
-- 回滚方式：
--   DROP TABLE IF EXISTS `ums_member_apply`;
--   DROP TABLE IF EXISTS `ums_member_favorite`;
--   ALTER TABLE `ums_member_account`
--     DROP COLUMN `point_balance`, DROP COLUMN `point_used`, DROP COLUMN `point_total`;
--   ALTER TABLE `ums_feedback`
--     DROP COLUMN `biz_type`, DROP COLUMN `contact_name`, DROP COLUMN `region`,
--     DROP COLUMN `address`, DROP COLUMN `handle_by`, DROP COLUMN `handle_remark`,
--     DROP COLUMN `appoint_time`, DROP COLUMN `store_id`;
--
-- 设计依据：docs/07-数据模型设计草案.md §4、§5
-- 注意：`ums_feedback` 已有 `type`(varchar) 字段，是自由文本，不复用；
--       新增 `biz_type`(int) 作业务枚举，语义不混淆。
-- ============================================================


-- ============================================================
-- 1. ums_feedback 加字段（预约 / 会员申请复用）
-- ============================================================

-- 1.1 biz_type：业务类型
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = 'weile-mall' AND table_name = 'ums_feedback' AND column_name = 'biz_type'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `ums_feedback` ADD COLUMN `biz_type` int(1) NOT NULL DEFAULT 1 COMMENT ''业务类型：1意见反馈 2预约申请 3企业会员申请 4门店会员申请 5成为代理''',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 1.2 contact_name：联系人姓名
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = 'weile-mall' AND table_name = 'ums_feedback' AND column_name = 'contact_name'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `ums_feedback` ADD COLUMN `contact_name` varchar(64) NULL DEFAULT NULL COMMENT ''联系人姓名'' AFTER `phone`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 1.3 region：地区
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = 'weile-mall' AND table_name = 'ums_feedback' AND column_name = 'region'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `ums_feedback` ADD COLUMN `region` varchar(128) NULL DEFAULT NULL COMMENT ''地区（省市区）'' AFTER `contact_name`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 1.4 address：详细地址
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = 'weile-mall' AND table_name = 'ums_feedback' AND column_name = 'address'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `ums_feedback` ADD COLUMN `address` varchar(255) NULL DEFAULT NULL COMMENT ''详细地址'' AFTER `region`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 1.5 handle_by：处理人（后台用户id）
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = 'weile-mall' AND table_name = 'ums_feedback' AND column_name = 'handle_by'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `ums_feedback` ADD COLUMN `handle_by` bigint(20) NULL DEFAULT NULL COMMENT ''处理人（后台用户id）''',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 1.6 handle_remark：处理备注
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = 'weile-mall' AND table_name = 'ums_feedback' AND column_name = 'handle_remark'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `ums_feedback` ADD COLUMN `handle_remark` varchar(500) NULL DEFAULT NULL COMMENT ''处理备注''',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 1.7 appoint_time：预约上门时间
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = 'weile-mall' AND table_name = 'ums_feedback' AND column_name = 'appoint_time'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `ums_feedback` ADD COLUMN `appoint_time` datetime(3) NULL DEFAULT NULL COMMENT ''预约上门时间''',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 1.8 store_id：门店（门店会员申请用）
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = 'weile-mall' AND table_name = 'ums_feedback' AND column_name = 'store_id'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `ums_feedback` ADD COLUMN `store_id` bigint(20) NULL DEFAULT NULL COMMENT ''门店id（门店会员申请用）''',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 1.9 索引：按业务类型 + 状态筛选预约列表
SET @idx_exists := (
  SELECT COUNT(*) FROM information_schema.statistics
  WHERE table_schema = 'weile-mall' AND table_name = 'ums_feedback' AND index_name = 'idx_biz_status'
);
SET @sql := IF(@idx_exists = 0,
  'ALTER TABLE `ums_feedback` ADD INDEX `idx_biz_status` (`biz_type`, `handle_status`)',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 1.10 索引：按创建人查询「我的预约」
SET @idx_exists := (
  SELECT COUNT(*) FROM information_schema.statistics
  WHERE table_schema = 'weile-mall' AND table_name = 'ums_feedback' AND index_name = 'idx_create_by'
);
SET @sql := IF(@idx_exists = 0,
  'ALTER TABLE `ums_feedback` ADD INDEX `idx_create_by` (`create_by`)',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;


-- ============================================================
-- 2. ums_member_account 加点数字段
--    参考图「已用点数 3852 / 总点数 10000100」——与积分是两套账本
-- ============================================================

-- 2.1 point_balance：当前可用点数
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = 'weile-mall' AND table_name = 'ums_member_account' AND column_name = 'point_balance'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `ums_member_account` ADD COLUMN `point_balance` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT ''当前可用点数''',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2.2 point_used：已用点数
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = 'weile-mall' AND table_name = 'ums_member_account' AND column_name = 'point_used'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `ums_member_account` ADD COLUMN `point_used` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT ''已用点数''',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2.3 point_total：累计获得点数
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = 'weile-mall' AND table_name = 'ums_member_account' AND column_name = 'point_total'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `ums_member_account` ADD COLUMN `point_total` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT ''累计获得点数''',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;


-- ============================================================
-- 3. ums_member_favorite：会员收藏
--    用 biz_type + biz_id 同时支持商品/视频/产品介绍，避免建多张表
-- ============================================================
CREATE TABLE IF NOT EXISTS `ums_member_favorite` (
  `id`          bigint(20)  NOT NULL AUTO_INCREMENT,
  `member_id`   bigint(20)  NOT NULL              COMMENT '会员id',
  `biz_type`    int(1)      NOT NULL              COMMENT '业务类型：1商品 2视频案例 3产品介绍',
  `biz_id`      bigint(20)  NOT NULL              COMMENT '业务id',
  `create_time` datetime(3) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_member_biz` (`member_id`, `biz_type`, `biz_id`),
  INDEX `idx_member_type` (`member_id`, `biz_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='会员收藏';


-- ============================================================
-- 4. ums_member_apply：会员申请（企业/门店/代理）
-- ============================================================
CREATE TABLE IF NOT EXISTS `ums_member_apply` (
  `id`            bigint(20)   NOT NULL AUTO_INCREMENT,
  `member_id`     bigint(20)   NOT NULL              COMMENT '申请人会员id',
  `apply_type`    int(1)       NOT NULL              COMMENT '申请类型：1企业会员 2门店会员 3成为代理',
  `company_name`  varchar(128) NULL DEFAULT NULL COMMENT '企业名称（企业会员）',
  `store_name`    varchar(128) NULL DEFAULT NULL COMMENT '门店名称（门店会员）',
  `contact_name`  varchar(64)  NULL DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(32)  NULL DEFAULT NULL COMMENT '联系电话',
  `region`        varchar(128) NULL DEFAULT NULL COMMENT '地区（省市区）',
  `address`       varchar(255) NULL DEFAULT NULL COMMENT '详细地址',
  `license_pic`   varchar(500) NULL DEFAULT NULL COMMENT '营业执照图（存key）',
  `remark`        varchar(500) NULL DEFAULT NULL COMMENT '申请说明',
  `audit_status`  int(1)       NOT NULL DEFAULT 0 COMMENT '审核状态：0待审 1通过 2拒绝',
  `audit_remark`  varchar(500) NULL DEFAULT NULL COMMENT '审核备注',
  `audit_by`      bigint(20)   NULL DEFAULT NULL COMMENT '审核人',
  `audit_time`    datetime(3)  NULL DEFAULT NULL COMMENT '审核时间',
  `create_by`     bigint(20)   NULL DEFAULT NULL,
  `create_time`   datetime(3)  NULL DEFAULT NULL,
  `update_by`     bigint(20)   NULL DEFAULT NULL,
  `update_time`   datetime(3)  NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_member_type` (`member_id`, `apply_type`),
  INDEX `idx_status` (`audit_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='会员申请（企业/门店/代理）';
