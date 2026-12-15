-- ============================================================
-- V20__create_cms_video_comment.sql
-- ------------------------------------------------------------
-- 目的：
--   落地视频评论功能（二期）：新增 cms_video_comment 表，
--   并给 cms_video_case 增加 comment_count 冗余计数列。
--
-- 影响表：
--   cms_video_comment（新建）
--   cms_video_case（新增 comment_count 列）
--
-- 可重复执行：是
--   - 建表用 CREATE TABLE IF NOT EXISTS
--   - 加列先查 information_schema，避免 MySQL 8 不支持 ADD COLUMN IF NOT EXISTS
--
-- 回滚方式：
--   DROP TABLE IF EXISTS `cms_video_comment`;
--   ALTER TABLE `cms_video_case` DROP COLUMN `comment_count`;
--
-- 设计依据：docs/07-数据模型设计草案.md §2.4
-- ============================================================

-- ------------------------------------------------------------
-- 1. cms_video_comment：视频评论（支持一级回复）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `cms_video_comment` (
  `id`           bigint(20)    NOT NULL AUTO_INCREMENT,
  `video_id`     bigint(20)    NOT NULL               COMMENT '视频id，对应 cms_video_case.id',
  `member_id`    bigint(20)    NOT NULL               COMMENT '评论会员id',
  `content`      varchar(1000) NOT NULL               COMMENT '评论内容',
  `parent_id`    bigint(20)    NULL     DEFAULT 0     COMMENT '父评论id，0为顶级评论',
  `audit_status` int(1)        NULL     DEFAULT 1     COMMENT '审核状态：0待审 1通过 2拒绝',
  `create_by`    bigint(20)    NULL     DEFAULT NULL,
  `create_time`  datetime(3)   NULL     DEFAULT NULL,
  `update_by`    bigint(20)    NULL     DEFAULT NULL,
  `update_time`  datetime(3)   NULL     DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_video_audit` (`video_id`, `audit_status`),
  INDEX `idx_parent` (`parent_id`),
  INDEX `idx_member` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='视频评论';

-- ------------------------------------------------------------
-- 2. cms_video_case 增加 comment_count 列
-- ------------------------------------------------------------
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'cms_video_case'
    AND column_name = 'comment_count'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `cms_video_case` ADD COLUMN `comment_count` int(11) NULL DEFAULT 0 COMMENT ''评论数（已通过审核）''',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 存量数据回填（只在计数为 NULL 时执行，可重复）
UPDATE `cms_video_case` c
SET c.`comment_count` = (
  SELECT COUNT(*) FROM `cms_video_comment` t
  WHERE t.`video_id` = c.`id` AND t.`audit_status` = 1
)
WHERE c.`comment_count` IS NULL;
