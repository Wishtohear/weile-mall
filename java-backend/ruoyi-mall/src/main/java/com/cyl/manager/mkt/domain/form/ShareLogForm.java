package com.cyl.manager.mkt.domain.form;

import lombok.Data;

/**
 * 分享记录上报表单（小程序进入分享链接时调用 /h5/share/add）。
 *
 * <p>字段来自前端 `share.js#decryptSpm()` 解析出的 `shareParams`：
 * {@code shareId} 为分享者会员id，{@code page} 为落地页路径，{@code query} 为业务参数
 * （普通商品为 {id: 商品id}，其余可能为字符串），{@code platform}/{@code from} 为中文名。
 *
 * @author weile
 */
@Data
public class ShareLogForm {

    /** 分享参数 spm 原文：shareId.page.query.platform.from */
    private String spm;

    /** 分享者会员id（字符串形式，来自 spm 第一段） */
    private String shareId;

    /** 落地页路径，如 /pages/goods/index */
    private String page;

    /** 页面业务参数，可能是对象或字符串 */
    private Object query;

    /** 分享平台名：H5 / WechatMiniProgram / App */
    private String platform;

    /** 分享方式名：forward / poster / link */
    private String from;

    /** 可选：业务场景标记 */
    private String scene;
}
