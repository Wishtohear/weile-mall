-- ============================================================
-- V5__create_cms_video.sql
-- ------------------------------------------------------------
-- 目的：
--   落地 S2 任务 2.5 的数据层 —— 「视频案例」域（cms_*）。
--   视频与商品无共用语义（无价格/库存/订单），因此独立建表，不塞进 pms_product。
--
-- 影响表（全部新建）：
--   cms_video_category     视频系列分类
--   cms_video_case         视频案例
--   cms_video_interaction  视频互动（点赞/收藏）
--
-- 可重复执行：是（全部 CREATE TABLE IF NOT EXISTS）
-- 不修改任何存量表，不影响既有数据。
--
-- 回滚方式：
--   DROP TABLE IF EXISTS `cms_video_interaction`;
--   DROP TABLE IF EXISTS `cms_video_case`;
--   DROP TABLE IF EXISTS `cms_video_category`;
--
-- 设计依据：docs/07-数据模型设计草案.md §2
-- 存储约定：video_url 存对象存储 key（如 video/2026/12/14/xxx.mp4），
--           展示时经 StorageService.getUrl() 生成 URL，见 AGENTS.md §7。
-- ============================================================


-- ------------------------------------------------------------
-- 1. cms_video_category：视频系列分类
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `cms_video_category` (
  `id`          bigint(20)   NOT NULL AUTO_INCREMENT,
  `parent_id`   bigint(20)   NULL     DEFAULT 0    COMMENT '父级id，0为顶级',
  `name`        varchar(64)  NOT NULL              COMMENT '系列名，如 幕影系列',
  `cover`       varchar(500) NULL     DEFAULT NULL COMMENT '系列封面（列表视图顶部横幅，存key）',
  `sort`        int(11)      NULL     DEFAULT 0    COMMENT '排序，越小越前',
  `show_status` int(1)       NULL     DEFAULT 1    COMMENT '显示状态：0不显示 1显示',
  `create_by`   bigint(20)   NULL     DEFAULT NULL,
  `create_time` datetime(3)  NULL     DEFAULT NULL,
  `update_by`   bigint(20)   NULL     DEFAULT NULL,
  `update_time` datetime(3)  NULL     DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_parent_sort` (`parent_id`, `sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='视频系列分类';


-- ------------------------------------------------------------
-- 2. cms_video_case：视频案例
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `cms_video_case` (
  `id`              bigint(20)   NOT NULL AUTO_INCREMENT,
  `category_id`     bigint(20)   NULL     DEFAULT NULL COMMENT '所属系列，对应 cms_video_category.id',
  `title`           varchar(255) NOT NULL              COMMENT '标题',
  `summary`         varchar(500) NULL     DEFAULT NULL COMMENT '简介/底部叠加文案',
  `cover_url`       varchar(500) NULL     DEFAULT NULL COMMENT '封面图（瀑布流用，存key）',
  `video_url`       varchar(500) NULL     DEFAULT NULL COMMENT '视频地址（存key，展示时生成URL）',
  `video_key`       varchar(500) NULL     DEFAULT NULL COMMENT '对象存储原始key（删除/签名用）',
  `duration`        int(11)      NULL     DEFAULT NULL COMMENT '时长（秒）',
  `width`           int(11)      NULL     DEFAULT NULL COMMENT '视频宽（px）',
  `height`          int(11)      NULL     DEFAULT NULL COMMENT '视频高（px）',
  `size_bytes`      bigint(20)   NULL     DEFAULT NULL COMMENT '文件大小（字节）',
  `tag`             varchar(32)  NULL     DEFAULT NULL COMMENT '角标文案，如 案例',
  `is_top`          int(1)       NULL     DEFAULT 0    COMMENT '是否置顶：0否 1是',
  `sort`            int(11)      NULL     DEFAULT 0    COMMENT '排序，越小越前',
  `publish_status`  int(1)       NULL     DEFAULT 1    COMMENT '上架状态：0下架 1上架',
  `view_count`      int(11)      NULL     DEFAULT 0    COMMENT '播放量',
  `like_count`      int(11)      NULL     DEFAULT 0    COMMENT '点赞数',
  `collect_count`   int(11)      NULL     DEFAULT 0    COMMENT '收藏数',
  `need_vip`        int(1)       NULL     DEFAULT 0    COMMENT '下载是否需会员权限：0否 1是',
  `create_by`       bigint(20)   NULL     DEFAULT NULL,
  `create_time`     datetime(3)  NULL     DEFAULT NULL,
  `update_by`       bigint(20)   NULL     DEFAULT NULL,
  `update_time`     datetime(3)  NULL     DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_cat_status_sort` (`category_id`, `publish_status`, `sort`),
  INDEX `idx_top` (`is_top`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='视频案例';


-- ------------------------------------------------------------
-- 3. cms_video_interaction：视频互动（点赞/收藏）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `cms_video_interaction` (
  `id`          bigint(20)  NOT NULL AUTO_INCREMENT,
  `video_id`    bigint(20)  NOT NULL              COMMENT '视频id，对应 cms_video_case.id',
  `member_id`   bigint(20)  NOT NULL              COMMENT '会员id',
  `type`        int(1)      NOT NULL              COMMENT '互动类型：1点赞 2收藏',
  `create_time` datetime(3) NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_video_member_type` (`video_id`, `member_id`, `type`),
  INDEX `idx_member` (`member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='视频互动记录';
