-- ============================================================
-- V27__vr_tools_config.sql
-- ------------------------------------------------------------
-- 目的：
--   VR 演示厅体验优化（docs/13 §31）：
--   新增 sys_config.mall.vr 配置默认项，供小程序右下角调色盘与背景音乐开关使用：
--     - bgmUrl  背景音乐地址（存 key 或完整 URL，留空则按钮提示未配置）
--     - bgmName 背景音乐名称
--     - palette 调色盘色板数组：[{name, color}]，用于给主画布叠加色调
--
-- 影响表：sys_config（插入 1 条配置）
-- 可重复执行：是（按 config_key NOT EXISTS 判重）
--
-- 回滚方式：
--   DELETE FROM `sys_config` WHERE `config_key` = 'mall.vr';
-- ============================================================

INSERT INTO `sys_config`
(`config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `remark`)
SELECT 'VR演示厅配置', 'mall.vr',
       '{"bgmUrl":"","bgmName":"","palette":[{"name":"原色","color":""},{"name":"暖白","color":"#F3E9DA"},{"name":"奶油","color":"#F2E2C4"},{"name":"雾灰","color":"#D9D9D9"},{"name":"深灰","color":"#8C8C8C"},{"name":"胡桃","color":"#7A5230"}]}',
       'N', 1, NOW(), 'JSON：{bgmUrl, bgmName, palette:[{name,color}]}'
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM (SELECT `config_key` FROM `sys_config`) c WHERE c.`config_key` = 'mall.vr'
);
