-- V38__remove_framework_branding.sql
-- 目的：清理管理端/小程序界面上可见的框架名（ruoyi / 若依）
--   1) sys_user.nick_name：管理员昵称「若依」→ 顶栏昵称与用户管理列表都会显示
--   2) sys_dept.dept_name / leader：部门名称「若依科技」、负责人「若依」
--   3) sys_notice.notice_title：两条历史公告标题里的「若依」
-- 影响表：sys_user、sys_dept、sys_notice（仅数据行，不改表结构）
-- 可重复执行：是（UPDATE 为幂等，重复执行结果相同）
-- 回滚方式：
--   UPDATE `sys_user` SET `nick_name` = '若依' WHERE `user_id` = 1;
--   UPDATE `sys_dept` SET `dept_name` = '若依科技' WHERE `dept_name` = '威勒商城';
--   UPDATE `sys_dept` SET `leader` = '若依' WHERE `leader` = '管理员';
--   UPDATE `sys_notice` SET `notice_title` = '温馨提醒：2018-07-01 若依新版本发布啦' WHERE `notice_title` = '温馨提醒：2018-07-01 威勒商城新版本发布啦';
--   UPDATE `sys_notice` SET `notice_title` = '维护通知：2018-07-01 若依系统凌晨维护' WHERE `notice_title` = '维护通知：2018-07-01 系统凌晨维护';
-- 说明：
--   * 不涉及 qrtz_locks.sched_name（'RuoyiScheduler'，Quartz 调度器内部锁名，非界面可见且改名会破坏调度）
--   * 不涉及 sys_oper_log.method（Java 方法全名，非界面可见）
--   * 不涉及 sys_menu / sys_config（现有数据已无框架名）

-- 1) 管理员昵称
UPDATE `sys_user` SET `nick_name` = '管理员' WHERE `nick_name` = '若依';

-- 2) 部门名称与负责人
UPDATE `sys_dept` SET `dept_name` = '威勒商城' WHERE `dept_name` = '若依科技';
UPDATE `sys_dept` SET `leader` = '管理员' WHERE `leader` = '若依';

-- 3) 历史公告标题
UPDATE `sys_notice` SET `notice_title` = '温馨提醒：2018-07-01 威勒商城新版本发布啦'
 WHERE `notice_title` = '温馨提醒：2018-07-01 若依新版本发布啦';
UPDATE `sys_notice` SET `notice_title` = '维护通知：2018-07-01 系统凌晨维护'
 WHERE `notice_title` = '维护通知：2018-07-01 若依系统凌晨维护';
