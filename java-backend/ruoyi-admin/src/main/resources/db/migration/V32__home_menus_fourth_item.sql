-- ============================================================
-- V32__home_menus_fourth_item.sql
-- ------------------------------------------------------------
-- 目的：
--   首页功能宫格按参考截图 S01 补齐为 4 格（docs/18 §4.1 #2/#3）。
--   参考截图为 2×2 四格：AI换家 / 视频案例 / 产品中心 / 设计上门；
--   AI 换家按 R8 不做，第 4 格补「VR演示厅」（复用 tab 页，零代码）。
--
--   仅当 `mall.homeMenus` 仍是 V13 预置的 3 项默认值时追加第 4 项，
--   运营已自定义（增删改过）的配置不覆盖。
--
-- 影响表：sys_config（只改 `mall.homeMenus` 一行，且条件严格匹配旧默认值）
-- 可重复执行：是（更新后值不再等于旧默认值，二次执行影响 0 行）
--
-- 回滚方式：
--   UPDATE `sys_config` SET `config_value` = '<V13 的 3 项默认值>'
--   WHERE `config_key` = 'mall.homeMenus';
-- ============================================================


UPDATE `sys_config`
SET `config_value` = '[{"title":"视频案例","subTitle":"VIDEO CASE STUDIES","icon":"","url":"/pages/case/index","highlight":false},{"title":"产品中心","subTitle":"PRODUCT CENTER","icon":"","url":"/pages/product/index","highlight":false},{"title":"设计上门","subTitle":"IN HOME DESIGN SERVICES","icon":"","url":"/pages/appointment/index","highlight":false},{"title":"VR演示厅","subTitle":"VR SHOWROOM","icon":"","url":"/pages/vr/index","highlight":false}]',
    `update_by` = 1,
    `update_time` = NOW()
WHERE `config_key` = 'mall.homeMenus'
  AND `config_value` = '[{"title":"视频案例","subTitle":"VIDEO CASE STUDIES","icon":"","url":"/pages/case/index","highlight":false},{"title":"产品中心","subTitle":"PRODUCT CENTER","icon":"","url":"/pages/product/index","highlight":false},{"title":"设计上门","subTitle":"IN HOME DESIGN SERVICES","icon":"","url":"/pages/appointment/index","highlight":false}]';
