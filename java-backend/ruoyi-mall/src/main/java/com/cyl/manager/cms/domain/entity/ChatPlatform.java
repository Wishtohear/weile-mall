package com.cyl.manager.cms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseAudit;
import lombok.Data;

/**
 * 客服外部平台对接配置 cms_chat_platform
 *
 * @author weile
 */
@Data
@TableName("cms_chat_platform")
public class ChatPlatform extends BaseAudit {
    private static final long serialVersionUID = 1L;

    /** 类型：通用 Webhook */
    public static final String TYPE_GENERIC = "generic";
    /** 类型：企业微信群机器人 */
    public static final String TYPE_WECOM = "wecom";
    /** 类型：飞书群机器人 */
    public static final String TYPE_FEISHU = "feishu";

    private Long id;

    /** 平台名称 */
    private String name;

    /** 类型：generic通用 / wecom企业微信机器人 / feishu飞书机器人 */
    private String platformType;

    /** 消息推送地址 */
    private String webhookUrl;

    /** 自定义请求头JSON（generic类型可用） */
    private String headers;

    /** 入站回推校验token */
    private String callbackToken;

    /** 是否启用：0停用 1启用 */
    private Integer enabled;

    /** 备注 */
    private String remark;
}
