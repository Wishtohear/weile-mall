package com.cyl.manager.cms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 视频互动记录（点赞/收藏）。
 *
 * <p>表无审计字段，只有 create_time，因此不继承 BaseAudit。
 *
 * @author weile
 */
@Data
@TableName("cms_video_interaction")
public class VideoInteraction {
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 视频id，对应 cms_video_case.id */
    private Long videoId;

    /** 会员id */
    private Long memberId;

    /** 互动类型：1点赞 2收藏 */
    private Integer type;

    private LocalDateTime createTime;
}
