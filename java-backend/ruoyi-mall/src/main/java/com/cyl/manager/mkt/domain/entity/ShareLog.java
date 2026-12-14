package com.cyl.manager.mkt.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 分享记录对象 mkt_share_log
 *
 * <p>记录分享者、分享参数 spm 原文及页面/平台信息，供分销「分享记录」页与
 * 新用户绑定来源追溯使用（S6 任务 6.3/6.7）。
 *
 * @author weile
 */
@Data
@TableName("mkt_share_log")
public class ShareLog {
    private Long id;

    /** 分享者会员id */
    private Long memberId;

    /** 分享参数 spm 原文（shareId.page.query.platform.from） */
    private String spm;

    /** 页面类型 */
    private String pageType;

    /** 页面业务id */
    private String pageId;

    /** 分享平台 */
    private String platform;

    /** 分享方式 */
    private String fromType;

    /** 业务场景 */
    private String shareScene;

    /** 通过该分享进入并注册的会员id */
    private Long openMemberId;

    private LocalDateTime createTime;
}
