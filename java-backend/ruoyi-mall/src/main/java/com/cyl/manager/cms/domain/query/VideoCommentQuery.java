package com.cyl.manager.cms.domain.query;

import lombok.Data;

/**
 * 视频评论管理端查询条件
 *
 * @author weile
 */
@Data
public class VideoCommentQuery {
    /** 视频id */
    private Long videoId;
    /** 评论会员id */
    private Long memberId;
    /** 审核状态：0待审 1通过 2拒绝 */
    private Integer auditStatus;
    /** 评论内容关键字 */
    private String keyword;
}
