-- ============================================================
-- V4__product_intro_param.sql
-- ------------------------------------------------------------
-- 目的：
--   落地 S2 任务 2.2 —— 支撑「产品介绍」（与商品同结构、无支付）与商品参数。
--   1. pms_product 新增 6 个字段（product_type 用于区分商品 / 产品介绍）
--   2. 新建 pms_product_param（详情页参数行，如 生产时间:20天）
--   3. 补 pms_product 查询索引
--
-- 影响表：
--   pms_product        （ALTER ADD COLUMN，逐列判存在）
--   pms_product_param  （CREATE TABLE IF NOT EXISTS）
--
-- 可重复执行：是
--   - ALTER 前逐列查 information_schema.columns
--   - 索引前查 information_schema.statistics
--   - 建表用 CREATE TABLE IF NOT EXISTS
--
-- 回滚方式：
--   DROP TABLE IF EXISTS `pms_product_param`;
--   ALTER TABLE `pms_product`
--     DROP COLUMN `product_type`, DROP COLUMN `price_original`,
--     DROP COLUMN `summary`,      DROP COLUMN `video_url`,
--     DROP COLUMN `video_cover`,  DROP COLUMN `series_id`;
--   ALTER TABLE `pms_product`
--     DROP INDEX `idx_type_status`, DROP INDEX `idx_category`, DROP INDEX `idx_series`;
--
-- 设计依据：docs/07-数据模型设计草案.md §1
-- ============================================================


-- ------------------------------------------------------------
-- 1. pms_product 加字段
-- ------------------------------------------------------------

-- 1.1 product_type：1=商城商品；2=产品介绍（无支付）
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = 'weile-mall'
    AND table_name = 'pms_product'
    AND column_name = 'product_type'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `pms_product` ADD COLUMN `product_type` int(1) NOT NULL DEFAULT 1 COMMENT ''产品类型：1商城商品 2产品介绍（无支付）'' AFTER `category_id`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 1.2 price_original：优惠前价（参考图「优惠前：¥0.00 元/平方」）
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = 'weile-mall'
    AND table_name = 'pms_product'
    AND column_name = 'price_original'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `pms_product` ADD COLUMN `price_original` decimal(10,2) NULL DEFAULT NULL COMMENT ''优惠前价'' AFTER `price`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 1.3 summary：副标题 / 卖点短句
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = 'weile-mall'
    AND table_name = 'pms_product'
    AND column_name = 'summary'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `pms_product` ADD COLUMN `summary` varchar(255) NULL DEFAULT NULL COMMENT ''副标题/卖点短句'' AFTER `name`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 1.4 video_url：详情视频地址（存对象存储 key，不存完整 URL）
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = 'weile-mall'
    AND table_name = 'pms_product'
    AND column_name = 'video_url'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `pms_product` ADD COLUMN `video_url` varchar(500) NULL DEFAULT NULL COMMENT ''详情视频地址（存key，展示时生成URL）'' AFTER `detail_mobile_html`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 1.5 video_cover：视频封面
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = 'weile-mall'
    AND table_name = 'pms_product'
    AND column_name = 'video_cover'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `pms_product` ADD COLUMN `video_cover` varchar(500) NULL DEFAULT NULL COMMENT ''视频封面'' AFTER `video_url`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 1.6 series_id：所属系列（一级分类冗余，便于列表筛选）
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = 'weile-mall'
    AND table_name = 'pms_product'
    AND column_name = 'series_id'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `pms_product` ADD COLUMN `series_id` bigint(20) NULL DEFAULT NULL COMMENT ''所属系列（一级分类冗余）''',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;


-- ------------------------------------------------------------
-- 2. pms_product 索引
-- ------------------------------------------------------------

-- 2.1 idx_type_status (product_type, publish_status)
SET @idx_exists := (
  SELECT COUNT(*) FROM information_schema.statistics
  WHERE table_schema = 'weile-mall'
    AND table_name = 'pms_product'
    AND index_name = 'idx_type_status'
);
SET @sql := IF(@idx_exists = 0,
  'ALTER TABLE `pms_product` ADD INDEX `idx_type_status` (`product_type`, `publish_status`)',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2.2 idx_category (category_id)
SET @idx_exists := (
  SELECT COUNT(*) FROM information_schema.statistics
  WHERE table_schema = 'weile-mall'
    AND table_name = 'pms_product'
    AND index_name = 'idx_category'
);
SET @sql := IF(@idx_exists = 0,
  'ALTER TABLE `pms_product` ADD INDEX `idx_category` (`category_id`)',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2.3 idx_series (series_id)
SET @idx_exists := (
  SELECT COUNT(*) FROM information_schema.statistics
  WHERE table_schema = 'weile-mall'
    AND table_name = 'pms_product'
    AND index_name = 'idx_series'
);
SET @sql := IF(@idx_exists = 0,
  'ALTER TABLE `pms_product` ADD INDEX `idx_series` (`series_id`)',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;


-- ------------------------------------------------------------
-- 3. pms_product_param：商品/产品参数（详情页参数行）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `pms_product_param` (
  `id`          bigint(20)   NOT NULL AUTO_INCREMENT,
  `product_id`  bigint(20)   NOT NULL COMMENT '商品id',
  `param_name`  varchar(64)  NOT NULL COMMENT '参数名，如 生产时间',
  `param_value` varchar(255) NULL     DEFAULT NULL COMMENT '参数值，如 20天',
  `sort`        int(11)      NULL     DEFAULT 0 COMMENT '排序',
  `create_by`   bigint(20)   NULL     DEFAULT NULL,
  `create_time` datetime(3)  NULL     DEFAULT NULL,
  `update_by`   bigint(20)   NULL     DEFAULT NULL,
  `update_time` datetime(3)  NULL     DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_product` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='商品参数';
