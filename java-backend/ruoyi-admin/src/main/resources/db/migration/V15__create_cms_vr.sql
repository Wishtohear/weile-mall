-- ============================================================
-- V15__create_cms_vr.sql
-- ------------------------------------------------------------
-- 目的：
--   落地 S2 任务 2.6 ——「VR 演示厅」域 4 张表（docs/07 §3）。
--   技术方案按 docs/11 D1 决策：首期先落「模式 A 花色模式 + 模式 B 空间场景」的
--   图片切换方案（S1 预渲染合成图），不引入 three.js / 3D 引擎。
--
-- 影响表（全部新建）：
--   cms_vr_scene      VR 场景（主画布图 + 维度标签）
--   cms_vr_material   VR 材质/色卡（纹理大图）
--   cms_vr_space      VR 户型/空间（空间场景模式左侧列表）
--   cms_vr_filter     VR 筛选维度配置（底部一级/二级筛选）
--
-- 可重复执行：是（全部 CREATE TABLE IF NOT EXISTS；预置数据用 INSERT IGNORE）
-- 不修改任何存量表，不影响既有数据。
--
-- 回滚方式：
--   DROP TABLE IF EXISTS `cms_vr_filter`;
--   DROP TABLE IF EXISTS `cms_vr_space`;
--   DROP TABLE IF EXISTS `cms_vr_material`;
--   DROP TABLE IF EXISTS `cms_vr_scene`;
-- ============================================================

-- ------------------------------------------------------------
-- 1. cms_vr_scene：VR 场景
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `cms_vr_scene` (
  `id`              bigint(20)   NOT NULL AUTO_INCREMENT,
  `mode`            int(1)       NOT NULL DEFAULT 1 COMMENT '1花色模式 2空间场景模式',
  `title`           varchar(128) NULL     DEFAULT NULL COMMENT '场景标题',
  `cover`           varchar(500) NULL     DEFAULT NULL COMMENT '缩略图（左侧列表用，存key）',
  `material_id`     bigint(20)   NULL     DEFAULT NULL COMMENT '关联材质（花色模式）',
  `space_id`        bigint(20)   NULL     DEFAULT NULL COMMENT '关联户型（空间模式）',
  `image_url`       varchar(500) NULL     DEFAULT NULL COMMENT '主画布合成图（存key）',
  `pano_url`        varchar(500) NULL     DEFAULT NULL COMMENT '全景图（存key，可选）',
  `image_key`       varchar(500) NULL     DEFAULT NULL COMMENT '对象存储原始key',
  `style_tags`      varchar(255) NULL     DEFAULT NULL COMMENT '风格标签，逗号分隔',
  `area_tags`       varchar(255) NULL     DEFAULT NULL COMMENT '面积标签，逗号分隔',
  `color_tags`      varchar(255) NULL     DEFAULT NULL COMMENT '配色标签，逗号分隔',
  `door_tags`       varchar(255) NULL     DEFAULT NULL COMMENT '门型标签，逗号分隔',
  `soft_tags`       varchar(255) NULL     DEFAULT NULL COMMENT '软装标签，逗号分隔',
  `position_tags`   varchar(255) NULL     DEFAULT NULL COMMENT '部位标签，逗号分隔',
  `sort`            int(11)      NULL     DEFAULT 0    COMMENT '排序，越小越前',
  `publish_status`  int(1)       NULL     DEFAULT 1    COMMENT '上架状态：0下架 1上架',
  `create_by`       bigint(20)   NULL     DEFAULT NULL,
  `create_time`     datetime(3)  NULL     DEFAULT NULL,
  `update_by`       bigint(20)   NULL     DEFAULT NULL,
  `update_time`     datetime(3)  NULL     DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_mode_status_sort` (`mode`, `publish_status`, `sort`),
  INDEX `idx_material` (`material_id`),
  INDEX `idx_space` (`space_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='VR场景';

-- ------------------------------------------------------------
-- 2. cms_vr_material：VR 材质（色卡）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `cms_vr_material` (
  `id`            bigint(20)   NOT NULL AUTO_INCREMENT,
  `group_id`      bigint(20)   NULL     DEFAULT 1    COMMENT '所属分组id（1高光类 2哑光类）',
  `group_name`    varchar(32)  NULL     DEFAULT NULL COMMENT '分组名称，如 高光类 / 哑光类',
  `name`          varchar(64)  NULL     DEFAULT NULL COMMENT '名称，如 幕影',
  `code`          varchar(64)  NULL     DEFAULT NULL COMMENT '编号，如 PW2810-SP12',
  `thumb`         varchar(500) NULL     DEFAULT NULL COMMENT '缩略图（存key）',
  `texture_url`   varchar(500) NULL     DEFAULT NULL COMMENT '纹理大图（主画布替换用，存key）',
  `sort`          int(11)      NULL     DEFAULT 0    COMMENT '排序，越小越前',
  `show_status`   int(1)       NULL     DEFAULT 1    COMMENT '显示状态：0不显示 1显示',
  `create_by`     bigint(20)   NULL     DEFAULT NULL,
  `create_time`   datetime(3)  NULL     DEFAULT NULL,
  `update_by`     bigint(20)   NULL     DEFAULT NULL,
  `update_time`   datetime(3)  NULL     DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_group_sort` (`group_id`, `sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='VR材质';

-- ------------------------------------------------------------
-- 3. cms_vr_space：VR 户型（空间）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `cms_vr_space` (
  `id`           bigint(20)   NOT NULL AUTO_INCREMENT,
  `name`         varchar(64)  NULL     DEFAULT NULL COMMENT '空间名，如 客厅/餐厅',
  `thumb`        varchar(500) NULL     DEFAULT NULL COMMENT '缩略图（存key）',
  `area`         varchar(32)  NULL     DEFAULT NULL COMMENT '面积，如 110平',
  `area_range`   varchar(32)  NULL     DEFAULT NULL COMMENT '面积区间，如 100-120平',
  `sort`         int(11)      NULL     DEFAULT 0    COMMENT '排序，越小越前',
  `show_status`  int(1)       NULL     DEFAULT 1    COMMENT '显示状态：0不显示 1显示',
  `create_by`    bigint(20)   NULL     DEFAULT NULL,
  `create_time`  datetime(3)  NULL     DEFAULT NULL,
  `update_by`    bigint(20)   NULL     DEFAULT NULL,
  `update_time`  datetime(3)  NULL     DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_sort` (`sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='VR户型';

-- ------------------------------------------------------------
-- 4. cms_vr_filter：VR 筛选维度配置
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `cms_vr_filter` (
  `id`          bigint(20)    NOT NULL AUTO_INCREMENT,
  `mode`        int(1)        NOT NULL DEFAULT 1 COMMENT '1花色模式 2空间模式',
  `code`        varchar(32)   NOT NULL            COMMENT '维度编码，如 style/area/color',
  `name`        varchar(64)   NOT NULL            COMMENT '维度名，如 风格',
  `options`     varchar(2000) NULL     DEFAULT NULL COMMENT '取值列表 JSON：[{"value":"modern","label":"现代风格"}]',
  `sort`        int(11)       NULL     DEFAULT 0    COMMENT '排序，越小越前',
  `show_status` int(1)        NULL     DEFAULT 1    COMMENT '显示状态：0不显示 1显示',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_mode_code` (`mode`, `code`),
  INDEX `idx_mode_sort` (`mode`, `sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='VR筛选维度配置';

-- ------------------------------------------------------------
-- 5. 预置筛选维度（仅维度名，取值 options 留空由运营在管理端配置）
-- ------------------------------------------------------------
INSERT IGNORE INTO `cms_vr_filter` (`mode`, `code`, `name`, `options`, `sort`, `show_status`) VALUES
(1, 'pattern',  '花色',       '[]', 1, 1),
(1, 'style',    '风格',       '[]', 2, 1),
(1, 'color',    '配色彩',     '[]', 3, 1),
(1, 'door',     '挑门型',     '[]', 4, 1),
(1, 'soft',     '搭软装',     '[]', 5, 1),
(1, 'position', '部位',       '[]', 6, 1),
(2, 'style',    '风格',       '[]', 1, 1),
(2, 'area',     '面积',       '[]', 2, 1);
