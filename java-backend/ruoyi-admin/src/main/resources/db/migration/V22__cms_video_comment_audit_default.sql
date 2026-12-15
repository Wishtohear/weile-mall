-- ============================================================
-- V22__cms_video_comment_audit_default.sql
-- ------------------------------------------------------------
-- 目的：
--   视频评论改为「先审后发」：将 cms_video_comment.audit_status 列默认值由 1(通过)
--   调整为 0(待审)，避免手工/其他渠道写入时绕过审核直接展示。
--
--   应用层（VideoCommentService.h5Add）已显式写入 audit_status=0，
--   本脚本仅统一表结构默认值。
--
-- 影响表：cms_video_comment
-- 可重复执行：是（先查 information_schema 的 COLUMN_DEFAULT，不一致才 ALTER）
--
-- 回滚方式：
--   ALTER TABLE `cms_video_comment` MODIFY COLUMN `audit_status` int(1) NULL DEFAULT 1
--     COMMENT '审核状态：0待审 1通过 2拒绝';
-- ============================================================

SET @cur_default := (
  SELECT COLUMN_DEFAULT FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'cms_video_comment'
    AND column_name = 'audit_status'
);
SET @sql := IF(@cur_default IS NULL OR @cur_default <> '0',
  'ALTER TABLE `cms_video_comment` MODIFY COLUMN `audit_status` int(1) NULL DEFAULT 0 COMMENT ''审核状态：0待审 1通过 2拒绝''',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
