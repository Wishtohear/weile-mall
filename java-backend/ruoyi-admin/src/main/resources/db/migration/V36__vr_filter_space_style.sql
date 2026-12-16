-- ============================================================
-- V36__vr_filter_space_style.sql
-- ------------------------------------------------------------
-- 目的：
--   补 VR 筛选维度「空间场景风格」（code=spaceStyle，mode=1 花色模式），
--   使管理端「VR演示厅 → 筛选维度」可直接维护，小程序底部维度行与参考截图一致。
--
-- 背景（docs/17 S02、docs/18 §4.5 #5）：
--   参考截图第一行维度为 花色 / 空间场景风格 / 风格 / 搭配色 / 挑门型 / 搭软装 / 部位，
--   V15 只预置了 6 个（缺「空间场景风格」）。
--
-- 注意（不改 Java 的前提下）：
--   后端 VrSceneQuery 没有独立的 spaceStyle 字段，场景按标签过滤只有 style_tags 一类；
--   因此小程序把 spaceStyle 与 style 一样按 style_tags 模糊匹配（见 pages/vr/index.vue 的 dimParamMap）。
--   运营配置「空间场景风格」取值时，需把对应值同时写进场景的 style_tags（或与风格共用词表）。
--   若后续需要两套独立词表，需要后端给 VrSceneQuery/cms_vr_scene 加独立标签列（另行立批次）。
--
-- 影响表：cms_vr_filter
-- 可重复执行：是（INSERT IGNORE + 带原值条件的 UPDATE，二次执行不改任何行）
--
-- 回滚方式：
--   UPDATE `cms_vr_filter` SET `sort` = 2 WHERE `mode` = 1 AND `code` = 'style' AND `sort` = 3;
--   DELETE FROM `cms_vr_filter` WHERE `mode` = 1 AND `code` = 'spaceStyle';
-- ============================================================


-- 1. 新增维度（options 留空，由运营在管理端配置取值；重复执行不覆盖已配置内容）
INSERT IGNORE INTO `cms_vr_filter` (`mode`, `code`, `name`, `options`, `sort`, `show_status`)
VALUES (1, 'spaceStyle', '空间场景风格', '[]', 2, 1);

-- 2. 把「风格」后移一位，保持 花色 → 空间场景风格 → 风格 的截图顺序
--    仅在「风格」仍是 V15 默认 sort=2 时调整，运营改过排序则不覆盖（重复执行无副作用）
UPDATE `cms_vr_filter` SET `sort` = 3
WHERE `mode` = 1 AND `code` = 'style' AND `sort` = 2;
