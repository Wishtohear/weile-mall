package com.cyl.manager.cms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 客服消息对象 cms_chat_message
 *
 * @author weile
 */
@Data
@TableName("cms_chat_message")
public class ChatMessage {
    private static final long serialVersionUID = 1L;

    /** 发送方：用户 */
    public static final int SENDER_USER = 1;
    /** 发送方：客服 */
    public static final int SENDER_ADMIN = 2;
    /** 发送方：系统 */
    public static final int SENDER_SYSTEM = 3;
    /** 发送方：外部平台 */
    public static final int SENDER_PLATFORM = 4;

    private Long id;

    /** 会话id */
    private Long conversationId;

    /** 会员id */
    private Long memberId;

    /** 发送方：1用户 2客服 3系统 4外部平台 */
    private Integer senderType;

    /** 发送者账号id（用户/管理员） */
    private Long senderId;

    /** 发送者名称 */
    private String senderName;

    /** 发送者头像 */
    private String senderAvatar;

    /** 消息类型：text/image/goods/order/system */
    private String msgType;

    /** 消息内容（文本或图片URL等） */
    private String content;

    /** 附加信息JSON */
    private String extra;

    /** 来源：mini / admin / webhook */
    private String source;

    /** 外部平台消息id */
    private String platformMsgId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
