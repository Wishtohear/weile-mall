-- ============================================================
-- V37__case_all_tab_config.sql
-- ------------------------------------------------------------
-- 目的：
--   固化案例页「全部」tab 的配置开关（docs/18 D7）：
--   小程序 `pages/case/index.vue` 按 `sys_config.mall.caseAllTab` 决定是否展示「全部」，
--   缺配置或读取失败一律按隐藏处理；此处补默认值 '0'（隐藏），
--   运营可在「系统管理 → 参数设置」把值改为 1/true 恢复「全部」入口。
--
--   新增 1 个配置键：
--     mall.caseAllTab  案例页是否展示「全部」tab（'0' 隐藏 / '1' 展示）
--
-- 影响表：sys_config（新增 1 行；已存在同 key 时不插入、不覆盖运营改过的值）
-- 可重复执行：是（INSERT IGNORE + 按 config_key 判重；sys_config.config_key 无唯一索引，
--             仅靠 INSERT IGNORE 无法去重，故叠加 WHERE NOT EXISTS）
--
-- 回滚方式：
--   DELETE FROM `sys_config` WHERE `config_key` = 'mall.caseAllTab';
-- ============================================================


INSERT IGNORE INTO `sys_config`
(`config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `remark`)
SELECT '案例页全部tab开关', 'mall.caseAllTab', '0', 'N', 1, NOW(),
       '案例展示页是否展示「全部」tab：0 隐藏（默认），1 展示'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM (SELECT `config_key` FROM `sys_config`) c
    WHERE c.`config_key` = 'mall.caseAllTab'
);
