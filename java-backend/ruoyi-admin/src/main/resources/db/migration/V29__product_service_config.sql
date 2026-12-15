-- ============================================================
-- V29__product_service_config.sql
-- ------------------------------------------------------------
-- 目的：
--   产品详情服务保障（docs/13 §34）：
--   sys_config 新增 mall.productService 配置默认项，供小程序商品详情页
--   「保障」区块使用，结构为数组：
--     [{ "id": 1, "name": "正品保障", "description": "…", "image": "图标key或URL" }]
--
-- 影响表：sys_config（插入 1 条配置）
-- 可重复执行：是（按 config_key NOT EXISTS 判重）
--
-- 回滚方式：
--   DELETE FROM `sys_config` WHERE `config_key` = 'mall.productService';
-- ============================================================

INSERT INTO `sys_config`
(`config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `remark`)
SELECT '服务保障配置', 'mall.productService',
       '[{"id":1,"name":"正品保障","description":"官方直供，品质可靠","image":""},{"id":2,"name":"专业配送","description":"全国配送，安全送达","image":""},{"id":3,"name":"售后无忧","description":"贴心售后，全程跟踪","image":""}]',
       'N', 1, NOW(), 'JSON 数组：[{id,name,description,image}]，商品详情页服务保障区块'
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM (SELECT `config_key` FROM `sys_config`) c WHERE c.`config_key` = 'mall.productService'
);
