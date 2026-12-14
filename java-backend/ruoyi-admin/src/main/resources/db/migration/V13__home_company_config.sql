-- ============================================================
-- V13__home_company_config.sql
-- ------------------------------------------------------------
-- 目的：
--   补齐首页聚合接口（/no-auth/home/index）与管理端「内容配置」所需的
--   sys_config 默认项（对应 docs/10 任务 2.13 与 docs/08 §7.1）。
--
--   新增 6 个配置键：
--     mall.homeBanners      首页轮播（JSON 数组）
--     mall.homeMenus        首页功能宫格（JSON 数组，3 项，不含 AI）
--     mall.homeSlogan       品牌主张短句（纯文本）
--     mall.homeVideoPromo   首页视频广告位（JSON 对象）
--     mall.homeIntroVideo   品牌介绍横卡（JSON 对象）
--     mall.companyCard      企业名片（JSON 对象）
--
--   说明：图片/视频字段默认留空（等待管理端上传真实素材），
--         只预置产品定义好的文案与跳转地址，不写入编造的业务数据。
--
-- 影响表：sys_config
-- 可重复执行：是（按 config_key 判重，不用固定 config_id，避免与其它环境 id 冲突）
--
-- 回滚方式：
--   DELETE FROM `sys_config` WHERE `config_key` IN
--     ('mall.homeBanners','mall.homeMenus','mall.homeSlogan',
--      'mall.homeVideoPromo','mall.homeIntroVideo','mall.companyCard');
-- ============================================================


-- 1. 首页轮播（空数组，由管理端上传真实 Banner）
INSERT INTO `sys_config`
(`config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `remark`)
SELECT '首页轮播图', 'mall.homeBanners', '[]', 'N', 1, NOW(), 'JSON 数组：[{id,imgUrl,linkUrl}]'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT `config_key` FROM `sys_config`) c WHERE c.`config_key` = 'mall.homeBanners');


-- 2. 首页功能宫格（3 项，按参考图去掉 AI 换家）
INSERT INTO `sys_config`
(`config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `remark`)
SELECT '首页功能宫格', 'mall.homeMenus',
       '[{"title":"视频案例","subTitle":"VIDEO CASE STUDIES","icon":"","url":"/pages/case/index","highlight":false},{"title":"产品中心","subTitle":"PRODUCT CENTER","icon":"","url":"/pages/product/index","highlight":false},{"title":"设计上门","subTitle":"IN HOME DESIGN SERVICES","icon":"","url":"/pages/appointment/index","highlight":false}]',
       'N', 1, NOW(), 'JSON 数组：[{title,subTitle,icon,url}]'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT `config_key` FROM `sys_config`) c WHERE c.`config_key` = 'mall.homeMenus');


-- 3. 品牌主张短句（纯文本）
INSERT INTO `sys_config`
(`config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `remark`)
SELECT '品牌主张', 'mall.homeSlogan', '同色·同纹·同质，空间饰面一体化', 'N', 1, NOW(), '纯文本，首页品牌主张展示'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT `config_key` FROM `sys_config`) c WHERE c.`config_key` = 'mall.homeSlogan');


-- 4. 首页视频广告位
INSERT INTO `sys_config`
(`config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `remark`)
SELECT '首页视频广告位', 'mall.homeVideoPromo', '{"cover":"","videoUrl":"","url":""}', 'N', 1, NOW(), 'JSON：{cover,videoUrl,url}'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT `config_key` FROM `sys_config`) c WHERE c.`config_key` = 'mall.homeVideoPromo');


-- 5. 品牌介绍横卡
INSERT INTO `sys_config`
(`config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `remark`)
SELECT '品牌介绍视频', 'mall.homeIntroVideo', '{"cover":"","title":"威勒介绍","desc":"","url":""}', 'N', 1, NOW(), 'JSON：{cover,title,desc,url}'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT `config_key` FROM `sys_config`) c WHERE c.`config_key` = 'mall.homeIntroVideo');


-- 6. 企业名片（品牌信息预置，联系方式留空待填）
INSERT INTO `sys_config`
(`config_name`, `config_key`, `config_value`, `config_type`, `create_by`, `create_time`, `remark`)
SELECT '企业名片', 'mall.companyCard',
       '{"brandLogo":"","brandName":"威勒","brandSub":"全空间·饰面系统","companyName":"","contactName":"","contactTitle":"","phone":"","entityName":"","wechat":"","latitude":0,"longitude":0,"address":""}',
       'N', 1, NOW(), 'JSON：企业名片，首页展示与微信/电话/导航按钮'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM (SELECT `config_key` FROM `sys_config`) c WHERE c.`config_key` = 'mall.companyCard');
