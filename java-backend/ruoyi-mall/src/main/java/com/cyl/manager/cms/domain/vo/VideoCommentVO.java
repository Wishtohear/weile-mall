package com.cyl.manager.cms.domain.vo;

import com.cyl.manager.cms.domain.entity.VideoComment;
import lombok.Data;

import java.util.List;

/**
 * 视频评论 视图对象
 *
 * <p>补充评论人昵称/头像、视频标题、回复目标昵称；
 * 小程序列表接口中顶级评论会带 {@code children}（已通过审核的回复）。
 *
 * @author weile
 */
@Data
public class VideoCommentVO extends VideoComment {
    /** 评论人昵称 */
    private String memberNickname;

    /** 评论人头像 */
    private String memberAvatar;

    /** 视频标题（管理端用） */
    private String videoTitle;

    /** 回复目标昵称（回复评论时展示） */
    private String parentMemberNickname;

    /** 子回复（顶级评论下） */
    private List<VideoCommentVO> children;
}
