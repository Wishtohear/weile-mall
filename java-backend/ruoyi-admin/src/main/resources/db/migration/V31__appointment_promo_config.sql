-- ============================================================
-- V31__appointment_promo_config.sql
-- ------------------------------------------------------------
-- 目的：
--   补齐预约申请页「营销长图」的配置项默认值（docs/18 §4.8 #4）。
--   小程序 `pages/appointment/index.vue` 已按 `mall.appointmentPromo`
--   读取该配置（值为图片地址或对象存储 key），此前库中无该 key，
--   导致预约页营销长图区块永远不展示。
--
--   新增 1 个配置键：
--     mall.appointmentPromo  预约申请页营销长图（纯文本：图片 URL / 存储 key，留空不占位）
--
--   说明：默认值留空（不写入编造素材），由管理端「内容配置 → 预约页营销图」上传。
--
-- 影响表：sys_config
-- 可重复执行：是（按 config_key 判重，不用固定 config_id，避免与其它环境 id 冲突）
--
-- 回滚方式：
--   DELETE FROM `sys_config` WHERE `config_key` = 'mall.appointmentPromo';
-- ============================================================


INSERT INTO `sys_config`
(`config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `remark`)
SELECT '预约页营销图', 'mall.appointmentPromo', '', 'N', 1, NOW(),
       '预约申请页底部营销长图，值为图片 URL 或对象存储 key，留空不占位'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM (SELECT `config_key` FROM `sys_config`) c
    WHERE c.`config_key` = 'mall.appointmentPromo'
);
