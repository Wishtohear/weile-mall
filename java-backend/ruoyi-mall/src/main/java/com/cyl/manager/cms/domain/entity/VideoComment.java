package com.cyl.manager.cms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.domain.BaseAudit;
import lombok.Data;

/**
 * 视频评论对象 cms_video_comment
 *
 * <p>评论支持嵌套回复：{@code parent_id} 为 0 表示顶级评论；回复某条回复时
 * {@code parent_id} 仍归到顶级评论（便于前端按顶级评论聚合展示），
 * 被回复的目标评论/会员记录在 {@code reply_to_comment_id} / {@code reply_to_member_id}。
 * 审核状态 {@code audit_status}：0待审 1通过 2拒绝，小程序只展示已通过。
 *
 * @author weile
 */
@Data
@TableName("cms_video_comment")
public class VideoComment extends BaseAudit {
    private static final long serialVersionUID = 1L;

    /** 审核状态：待审 */
    public static final int AUDIT_PENDING = 0;
    /** 审核状态：通过 */
    public static final int AUDIT_PASS = 1;
    /** 审核状态：拒绝 */
    public static final int AUDIT_REJECT = 2;

    private Long id;

    /** 视频id */
    private Long videoId;

    /** 评论会员id */
    private Long memberId;

    /** 评论内容 */
    private String content;

    /** 父评论id，0为顶级评论；回复某条回复时仍归到其顶级评论下 */
    private Long parentId;

    /** 回复的目标评论id（回复某条回复时记录，回复顶级评论时为空） */
    private Long replyToCommentId;

    /** 回复的目标会员id（回复某条回复时记录，回复顶级评论时为空） */
    private Long replyToMemberId;

    /** 审核状态：0待审 1通过 2拒绝 */
    private Integer auditStatus;
}
