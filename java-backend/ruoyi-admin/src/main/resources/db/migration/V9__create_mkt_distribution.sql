-- ============================================================
-- V9__create_mkt_distribution.sql
-- ------------------------------------------------------------
-- 目的：
--   落地 S2 任务 2.10 的数据层 —— 分销域（mkt_*）。
--   一个分销商表 + 佣金规则 + 佣金流水 + 提现申请，共 4 张表。
--
-- 影响表（全部新建）：
--   ums_distributor        分销商
--   mkt_commission_rule    佣金规则
--   mkt_commission_log     佣金流水
--   mkt_withdraw           提现申请
--
-- 可重复执行：是（全部 CREATE TABLE IF NOT EXISTS）
--
-- 回滚方式：
--   DROP TABLE IF EXISTS `mkt_withdraw`;
--   DROP TABLE IF EXISTS `mkt_commission_log`;
--   DROP TABLE IF EXISTS `mkt_commission_rule`;
--   DROP TABLE IF EXISTS `ums_distributor`;
--
-- 设计依据：docs/07-数据模型设计草案.md §6
-- 说明：首期只做一级分销，直接用 `ums_member.spread_uid` 表达上下级，
--       不建 mkt_distributor_relation（多级团队表），避免过度设计。
-- ============================================================


-- ------------------------------------------------------------
-- 1. ums_distributor：分销商
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `ums_distributor` (
  `id`                 bigint(20)    NOT NULL AUTO_INCREMENT,
  `member_id`          bigint(20)    NOT NULL              COMMENT '会员id',
  `level`              int(1)        NOT NULL DEFAULT 1    COMMENT '分销等级',
  `status`             int(1)        NOT NULL DEFAULT 0    COMMENT '状态：0待审 1正常 2冻结 3拒绝',
  `real_name`          varchar(64)   NULL DEFAULT NULL     COMMENT '真实姓名',
  `phone`              varchar(32)   NULL DEFAULT NULL     COMMENT '联系电话',
  `apply_time`         datetime(3)   NULL DEFAULT NULL     COMMENT '申请时间',
  `audit_by`           bigint(20)    NULL DEFAULT NULL     COMMENT '审核人',
  `audit_time`         datetime(3)   NULL DEFAULT NULL     COMMENT '审核时间',
  `audit_remark`       varchar(500)  NULL DEFAULT NULL     COMMENT '审核备注',
  `total_commission`   decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT '累计佣金',
  `frozen_commission`  decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT '冻结中佣金',
  `settled_commission` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT '已结算佣金',
  `create_by`          bigint(20)    NULL DEFAULT NULL,
  `create_time`        datetime(3)   NULL DEFAULT NULL,
  `update_by`          bigint(20)    NULL DEFAULT NULL,
  `update_time`        datetime(3)   NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_member` (`member_id`),
  INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='分销商';


-- ------------------------------------------------------------
-- 2. mkt_commission_rule：佣金规则
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mkt_commission_rule` (
  `id`            bigint(20)   NOT NULL AUTO_INCREMENT,
  `name`          varchar(64)  NULL DEFAULT NULL COMMENT '规则名称',
  `level`         int(1)       NOT NULL DEFAULT 0 COMMENT '适用分销等级，0为默认',
  `rate1`         decimal(6,4) NOT NULL DEFAULT 0.0000 COMMENT '一级佣金比例，如 0.1000',
  `rate2`         decimal(6,4) NOT NULL DEFAULT 0.0000 COMMENT '二级佣金比例（首期不做二级，保留字段）',
  `calc_base`     int(1)       NOT NULL DEFAULT 1 COMMENT '计算基数：1按订单实付 2按利润',
  `settle_days`   int(11)      NOT NULL DEFAULT 15 COMMENT '订单完成后N天可结算',
  `enable_status` int(1)       NOT NULL DEFAULT 1 COMMENT '启用状态：0停用 1启用',
  `create_by`     bigint(20)   NULL DEFAULT NULL,
  `create_time`   datetime(3)  NULL DEFAULT NULL,
  `update_by`     bigint(20)   NULL DEFAULT NULL,
  `update_time`   datetime(3)  NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_level_status` (`level`, `enable_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='佣金规则';


-- ------------------------------------------------------------
-- 3. mkt_commission_log：佣金流水
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mkt_commission_log` (
  `id`             bigint(20)    NOT NULL AUTO_INCREMENT,
  `distributor_id` bigint(20)    NOT NULL              COMMENT '分销商id',
  `member_id`      bigint(20)    NOT NULL              COMMENT '受益人会员id',
  `from_member_id` bigint(20)    NULL DEFAULT NULL     COMMENT '下单人会员id',
  `order_id`       bigint(20)    NULL DEFAULT NULL     COMMENT '订单id',
  `order_no`       varchar(64)   NULL DEFAULT NULL     COMMENT '订单号',
  `order_amount`   decimal(10,2) NULL DEFAULT NULL     COMMENT '订单金额',
  `rate`           decimal(6,4)  NULL DEFAULT NULL     COMMENT '佣金比例',
  `amount`         decimal(10,2) NOT NULL              COMMENT '佣金金额',
  `level`          int(1)        NOT NULL DEFAULT 1    COMMENT '层级 1/2',
  `status`         int(1)        NOT NULL DEFAULT 0    COMMENT '状态：0待结算 1可结算 2已结算 3已失效',
  `settle_time`    datetime(3)   NULL DEFAULT NULL     COMMENT '结算时间',
  `remark`         varchar(255)  NULL DEFAULT NULL     COMMENT '备注',
  `create_by`      bigint(20)    NULL DEFAULT NULL,
  `create_time`    datetime(3)   NULL DEFAULT NULL,
  `update_by`      bigint(20)    NULL DEFAULT NULL,
  `update_time`    datetime(3)   NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_distributor_status` (`distributor_id`, `status`),
  INDEX `idx_member` (`member_id`),
  INDEX `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='佣金流水';


-- ------------------------------------------------------------
-- 4. mkt_withdraw：提现申请
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `mkt_withdraw` (
  `id`             bigint(20)    NOT NULL AUTO_INCREMENT,
  `distributor_id` bigint(20)    NOT NULL              COMMENT '分销商id',
  `member_id`      bigint(20)    NOT NULL              COMMENT '会员id',
  `amount`         decimal(10,2) NOT NULL              COMMENT '提现金额',
  `fee`            decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '手续费',
  `real_amount`    decimal(10,2) NULL DEFAULT NULL     COMMENT '实际到账金额',
  `channel`        int(1)        NOT NULL DEFAULT 1    COMMENT '渠道：1微信零钱 2银行卡 3支付宝',
  `account_info`   varchar(500)  NULL DEFAULT NULL     COMMENT '收款账户信息',
  `status`         int(1)        NOT NULL DEFAULT 0    COMMENT '状态：0待审 1已通过(打款中) 2已打款 3拒绝',
  `audit_by`       bigint(20)    NULL DEFAULT NULL     COMMENT '审核人',
  `audit_time`     datetime(3)   NULL DEFAULT NULL     COMMENT '审核时间',
  `audit_remark`   varchar(500)  NULL DEFAULT NULL     COMMENT '审核备注',
  `pay_no`         varchar(64)   NULL DEFAULT NULL     COMMENT '支付单号',
  `pay_time`       datetime(3)   NULL DEFAULT NULL     COMMENT '打款时间',
  `create_by`      bigint(20)    NULL DEFAULT NULL,
  `create_time`    datetime(3)   NULL DEFAULT NULL,
  `update_by`      bigint(20)    NULL DEFAULT NULL,
  `update_time`    datetime(3)   NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_distributor_status` (`distributor_id`, `status`),
  INDEX `idx_member` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='提现申请';

-- ------------------------------------------------------------
-- 5. 默认佣金规则（可重复执行）
--    没有规则时下单无法算佣金，这里给一条默认值：一级 10%
-- ------------------------------------------------------------
INSERT IGNORE INTO `mkt_commission_rule`
(`id`, `name`, `level`, `rate1`, `rate2`, `calc_base`, `settle_days`, `enable_status`,
 `create_by`, `create_time`)
VALUES (1, '默认分销规则', 0, 0.1000, 0.0000, 1, 15, 1, 1, NOW());
