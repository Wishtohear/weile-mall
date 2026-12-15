-- ============================================================
-- V25__video_download_limit.sql
-- ------------------------------------------------------------
-- 目的：
--   视频下载频控与统计（docs/13 §二十八）：
--   1. 新建 cms_video_download_log 记录每次会员下载（视频/会员快照 + 时间），
--      供管理端「内容管理 → 下载记录」查询与统计；
--   2. 新增 sys_config.mall.videoDownload 下载配置默认项：
--      {"maxPerDay":0} —— 单会员每天可下载次数上限，0 表示不限制；
--   3. 新增「下载记录」菜单（挂在 2400 内容管理下）与列表权限码，授权超管。
--
-- 影响表（新增/变更）：
--   cms_video_download_log（新建）
--   sys_config（插入 1 条配置）
--   sys_menu / sys_role_menu（菜单 2740-2744）
--
-- 可重复执行：是
--   - 建表 CREATE TABLE IF NOT EXISTS
--   - 配置按 config_key NOT EXISTS 判重
--   - 菜单固定 menu_id + ON DUPLICATE KEY UPDATE，授权带 NOT EXISTS
--
-- 回滚方式：
--   DELETE FROM `sys_role_menu` WHERE `menu_id` BETWEEN 2740 AND 2744;
--   DELETE FROM `sys_menu` WHERE `menu_id` BETWEEN 2740 AND 2744;
--   DELETE FROM `sys_config` WHERE `config_key` = 'mall.videoDownload';
--   DROP TABLE IF EXISTS `cms_video_download_log`;
-- ============================================================

-- ------------------------------------------------------------
-- 1. cms_video_download_log：视频下载记录
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `cms_video_download_log` (
  `id`              bigint(20)   NOT NULL AUTO_INCREMENT,
  `video_id`        bigint(20)   NOT NULL              COMMENT '视频id，对应 cms_video_case.id',
  `video_title`     varchar(255) NULL DEFAULT NULL     COMMENT '视频标题快照',
  `member_id`       bigint(20)   NOT NULL              COMMENT '下载会员id',
  `member_nickname` varchar(64)  NULL DEFAULT NULL     COMMENT '会员昵称快照',
  `create_time`     datetime(3)  NULL DEFAULT NULL     COMMENT '下载时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_video` (`video_id`),
  INDEX `idx_member_time` (`member_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='视频下载记录';

-- ------------------------------------------------------------
-- 2. sys_config.mall.videoDownload 下载配置默认项
-- ------------------------------------------------------------
INSERT INTO `sys_config`
(`config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `remark`)
SELECT '下载配置', 'mall.videoDownload',
       '{"maxPerDay":0}',
       'N', 1, NOW(), 'JSON：{maxPerDay:单会员每天下载次数上限，0=不限制}'
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM (SELECT `config_key` FROM `sys_config`) c WHERE c.`config_key` = 'mall.videoDownload'
);

-- ------------------------------------------------------------
-- 3. 菜单：下载记录（2400 内容管理 → 视频下载记录）
-- ------------------------------------------------------------
INSERT INTO `sys_menu`
(`menu_id`, `menu_name`, `parent_id`, `order_num`, `path`, `component`, `is_frame`, `is_cache`,
 `menu_type`, `visible`, `status`, `perms`, `icon`, `create_by`, `create_time`, `remark`)
VALUES
(2740, '下载记录', 2400, 4, 'videoDownload', 'cms/videoDownload/index', 1, 0, 'C', '0', '0', '', 'download', 1, NOW(), '视频下载记录与统计'),
(2741, '下载记录列表', 2740, 1, '#', NULL, 1, 0, 'F', '0', '0', 'cms:videoDownload:list', '#', 1, NOW(), '')
ON DUPLICATE KEY UPDATE `menu_name` = VALUES(`menu_name`), `parent_id` = VALUES(`parent_id`),
  `path` = VALUES(`path`), `component` = VALUES(`component`), `menu_type` = VALUES(`menu_type`),
  `perms` = VALUES(`perms`);

INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, m.`menu_id`
FROM `sys_menu` m
WHERE m.`menu_id` BETWEEN 2740 AND 2744
  AND NOT EXISTS (
    SELECT 1 FROM (SELECT `menu_id` FROM `sys_role_menu` WHERE role_id = 1) rm
    WHERE rm.`menu_id` = m.`menu_id`
  );
