-- ============================================================
-- V14__create_mkt_share_log.sql
-- ------------------------------------------------------------
-- 目的：
--   落地 S6 任务 6.3/6.7 的分享记录埋点表。
--   记录「谁（分享者）分享了什么页面给谁（后续注册的会员）」，
--   支撑小程序「分享记录」页与分销团队的上游来源追溯。
--
-- 影响表（新建）：
--   mkt_share_log  分享记录
--
-- 可重复执行：是（CREATE TABLE IF NOT EXISTS）
--
-- 回滚方式：
--   DROP TABLE IF EXISTS `mkt_share_log`;
--
-- 设计依据：docs/10 S6 任务 6.3 / D18（share/add、share/list 建议实现）
-- ============================================================

CREATE TABLE IF NOT EXISTS `mkt_share_log` (
  `id`            bigint(20)    NOT NULL AUTO_INCREMENT,
  `member_id`     bigint(20)    NOT NULL              COMMENT '分享者会员id',
  `spm`           varchar(200)  NULL DEFAULT NULL     COMMENT '分享参数 spm 原文',
  `page_type`     varchar(16)   NULL DEFAULT NULL     COMMENT '页面类型：1首页 2商品 3拼团 4秒杀 5参团',
  `page_id`       varchar(64)   NULL DEFAULT NULL     COMMENT '页面业务id（商品id等）',
  `platform`      varchar(32)   NULL DEFAULT NULL     COMMENT '分享平台 H5/WechatMiniProgram/App',
  `from_type`     varchar(32)   NULL DEFAULT NULL     COMMENT '分享方式 forward/poster/link',
  `share_scene`   varchar(32)   NULL DEFAULT NULL     COMMENT '业务场景：goods/index/shared',
  `open_member_id` bigint(20)   NULL DEFAULT NULL     COMMENT '通过该分享进入并注册的会员id（回填）',
  `create_time`   datetime(3)   NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_member` (`member_id`),
  INDEX `idx_spm` (`spm`),
  INDEX `idx_open_member` (`open_member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='分享记录';
