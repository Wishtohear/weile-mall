package com.ruoyi.common.utils;

/**
 * 操作日志「操作方法」脱敏工具。
 *
 * <p>背景：操作日志里保存的是 Java 方法全限定名（包名 + 类名 + 方法名），
 * 例如 {@code com.ruoyi.web.controller.system.SysConfigController.refreshCache()}，
 * 其中包含框架包名，会原样出现在管理端「操作日志 → 详细」弹层与导出的 xlsx 里。
 *
 * <p>这里只做**展示层脱敏**：去掉包名，保留「类名.方法名()」（如 {@code SysConfigController.refreshCache()}）。
 * 包名、类名本身不改动（不改包结构、不改类名、不改接口路径），只是不让包名出现在界面上。
 *
 * @author weile
 */
public class OperMethodUtils
{
    private OperMethodUtils()
    {
    }

    /**
     * 去掉方法全限定名里的包名，只保留「类名.方法名()」。
     *
     * <p>规则：按 '.' 从右往左切，保留最后两段。
     * <ul>
     *   <li>{@code com.ruoyi.web.controller.system.SysConfigController.refreshCache()} → {@code SysConfigController.refreshCache()}</li>
     *   <li>{@code com.cyl.manager.pms.controller.ProductController.list()} → {@code ProductController.list()}</li>
     *   <li>没有包名时原样返回（如 {@code ryTask.ryParams('ry')}）</li>
     * </ul>
     *
     * @param method 方法全限定名，允许为 null / 空
     * @return 脱敏后的展示文本
     */
    public static String desensitize(String method)
    {
        if (method == null || method.isEmpty())
        {
            return method;
        }
        int lastDot = method.lastIndexOf('.');
        if (lastDot < 0)
        {
            // 没有 '.'，无从切分
            return method;
        }
        int prevDot = method.lastIndexOf('.', lastDot - 1);
        if (prevDot < 0)
        {
            // 只有一段带类名的（如 xxx.refreshCache()），保留原样
            return method;
        }
        return method.substring(prevDot + 1);
    }
}
