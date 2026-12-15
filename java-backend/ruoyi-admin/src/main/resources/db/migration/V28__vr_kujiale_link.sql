-- ============================================================
-- V28__vr_kujiale_link.sql
-- ------------------------------------------------------------
-- 目的：
--   VR 演示厅兼容酷家乐 3D/全景链接（docs/13 §33）：
--   cms_vr_scene 新增 kujiale_url 列，保存酷家乐云设计分享链接，
--   例如 https://yun.kujiale.com/design/3FO3E9VYDTGV/show
--
-- 影响表：cms_vr_scene（新增 1 列）
-- 可重复执行：是（加列前先查 information_schema.columns）
--
-- 回滚方式：
--   ALTER TABLE `cms_vr_scene` DROP COLUMN `kujiale_url`;
-- ============================================================

SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'cms_vr_scene'
    AND column_name = 'kujiale_url'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `cms_vr_scene` ADD COLUMN `kujiale_url` varchar(1000) NULL DEFAULT NULL COMMENT ''酷家乐3D/全景链接（kujiale.com 域名）'' AFTER `pano_url`',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
