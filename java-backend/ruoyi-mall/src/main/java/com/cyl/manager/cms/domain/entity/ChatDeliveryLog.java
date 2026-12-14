package com.cyl.manager.cms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 客服外部平台推送日志 cms_chat_delivery_log
 *
 * @author weile
 */
@Data
@TableName("cms_chat_delivery_log")
public class ChatDeliveryLog {
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 消息id */
    private Long messageId;

    /** 会话id */
    private Long conversationId;

    /** 平台id */
    private Long platformId;

    /** 事件：chat.message / chat.conversation.close / test */
    private String event;

    /** 推送请求体 */
    private String requestBody;

    /** 推送响应体 */
    private String responseBody;

    /** HTTP状态码 */
    private Integer httpStatus;

    /** 是否成功：0否 1是 */
    private Integer success;

    /** 失败原因 */
    private String error;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
