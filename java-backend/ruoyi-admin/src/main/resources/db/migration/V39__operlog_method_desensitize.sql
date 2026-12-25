-- V39__operlog_method_desensitize.sql
-- 目的：把历史操作日志里「操作方法」中的包名去掉，只保留「类名.方法名()」
--   （历史行存的是 Java 方法全限定名，含框架包名，会原样出现在管理端
--    「操作日志 → 详细」弹层与导出的 xlsx 里）
-- 影响表：sys_oper_log（仅数据行，不改表结构）
-- 可重复执行：是（UPDATE 幂等，重复执行结果相同）
-- 回滚方式：脚本无法还原原始包名；如需还原请从备份恢复
--   UPDATE `sys_oper_log` SET `method` = CONCAT('com.ruoyi.web.controller.system.', `method`)
--    WHERE `method` = 'SysConfigController.refreshCache()';
-- 说明：写入口（LogAspect）与读/导出口（SysOperlogController）均已做脱敏，
--   本脚本只负责把库里存量行也一并清理干净。

UPDATE `sys_oper_log` SET `method` = 'SysConfigController.refreshCache()'
 WHERE `method` = 'com.ruoyi.web.controller.system.SysConfigController.refreshCache()';
