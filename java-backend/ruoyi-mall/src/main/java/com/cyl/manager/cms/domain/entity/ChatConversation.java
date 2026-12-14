package com.cyl.manager.cms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseAudit;
import lombok.Data;

/**
 * 客服会话对象 cms_chat_conversation
 *
 * <p>一个会员一条会话；客服结束后可重新开启。
 *
 * @author weile
 */
@Data
@TableName("cms_chat_conversation")
public class ChatConversation extends BaseAudit {
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 会员id */
    private Long memberId;

    /** 会员昵称快照 */
    private String memberNickname;

    /** 会员头像快照 */
    private String memberAvatar;

    /** 最后一条消息预览 */
    private String lastMessage;

    /** 最后一条消息时间 */
    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private java.time.LocalDateTime lastMessageTime;

    /** 最后发送方：1用户 2客服 3系统 4外部平台 */
    private Integer lastSenderType;

    /** 管理端未读数 */
    private Integer unreadAdmin;

    /** 会员端未读数 */
    private Integer unreadMember;

    /** 会话状态：1进行中 0已结束 */
    private Integer status;

    /** 来源：mini小程序 */
    private String source;
}
