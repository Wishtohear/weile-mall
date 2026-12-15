-- ============================================================
-- V30__poster_config.sql
-- ------------------------------------------------------------
-- 目的：
--   分享海报背景图可配置（docs/13 §35）：
--   sys_config 新增 mall.poster 配置默认项，供小程序邀请海报读取：
--     - bg：海报背景图（对象存储 key 或完整 URL，留空则使用内置纯色背景）
--
-- 影响表：sys_config（插入 1 条配置）
-- 可重复执行：是（按 config_key NOT EXISTS 判重）
--
-- 回滚方式：
--   DELETE FROM `sys_config` WHERE `config_key` = 'mall.poster';
-- ============================================================

INSERT INTO `sys_config`
(`config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `remark`)
SELECT '分享海报配置', 'mall.poster',
       '{"bg":""}',
       'N', 1, NOW(), 'JSON：{bg} 海报背景图；留空则使用内置纯色背景'
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM (SELECT `config_key` FROM `sys_config`) c WHERE c.`config_key` = 'mall.poster'
);
