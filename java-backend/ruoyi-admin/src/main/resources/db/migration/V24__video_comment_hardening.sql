-- ============================================================
-- V24__video_comment_hardening.sql
-- ------------------------------------------------------------
-- 目的：
--   视频评论加固（docs/13 §27）：
--   1. cms_video_comment 新增「回复目标」两列，支持「回复某条回复」的嵌套指向：
--      - reply_to_comment_id：被回复的评论id（回复顶级评论时为 NULL）
--      - reply_to_member_id ：被回复的会员id（回复顶级评论时为 NULL）
--   2. 新增 sys_config.mall.comment 评论配置默认项：
--      敏感词列表 / 评论最大长度 / 每分钟条数 / 每天条数
--      （0 表示不限制；可在管理端「内容配置 → 评论配置」修改）
--
-- 影响表：
--   cms_video_comment（加 2 列）
--   sys_config（插入 1 条配置）
--
-- 可重复执行：是
--   - 加列先查 information_schema.columns
--   - 配置项按 config_key NOT EXISTS 判重
--
-- 回滚方式：
--   ALTER TABLE `cms_video_comment` DROP COLUMN `reply_to_comment_id`;
--   ALTER TABLE `cms_video_comment` DROP COLUMN `reply_to_member_id`;
--   DELETE FROM `sys_config` WHERE `config_key` = 'mall.comment';
-- ============================================================

-- ------------------------------------------------------------
-- 1. cms_video_comment 增加 reply_to_comment_id
-- ------------------------------------------------------------
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'cms_video_comment'
    AND column_name = 'reply_to_comment_id'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `cms_video_comment` ADD COLUMN `reply_to_comment_id` bigint(20) NULL DEFAULT NULL COMMENT ''回复的目标评论id（回复某条回复时记录）''',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ------------------------------------------------------------
-- 2. cms_video_comment 增加 reply_to_member_id
-- ------------------------------------------------------------
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.columns
  WHERE table_schema = DATABASE()
    AND table_name = 'cms_video_comment'
    AND column_name = 'reply_to_member_id'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE `cms_video_comment` ADD COLUMN `reply_to_member_id` bigint(20) NULL DEFAULT NULL COMMENT ''回复的目标会员id（回复某条回复时记录）''',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- ------------------------------------------------------------
-- 3. sys_config.mall.comment 评论配置默认项
-- ------------------------------------------------------------
INSERT INTO `sys_config`
(`config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `remark`)
SELECT '评论配置', 'mall.comment',
       '{"sensitiveWords":[],"maxContentLength":1000,"maxPerMinute":5,"maxPerDay":50}',
       'N', 1, NOW(), 'JSON：{sensitiveWords:[], maxContentLength:1-1000, maxPerMinute:0=不限制, maxPerDay:0=不限制}'
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM (SELECT `config_key` FROM `sys_config`) c WHERE c.`config_key` = 'mall.comment'
);
