package com.cyl.manager.cms.domain.vo;

import com.cyl.manager.cms.domain.entity.VideoCase;
import lombok.Data;

/**
 * 视频案例 视图对象
 *
 * <p>在实体基础上补 {@code coverUrlFull} / {@code videoUrlFull} 两个可直接播放/展示的完整地址，
 * 库里仍然只存 key（见 AGENTS.md §7）。
 *
 * @author weile
 */
@Data
public class VideoCaseVO extends VideoCase {
    /** 封面完整地址（由 key 生成） */
    private String coverUrlFull;

    /** 视频完整地址（由 key 生成） */
    private String videoUrlFull;

    /** 所属系列名 */
    private String categoryName;

    /** 当前会员是否已点赞 */
    private Boolean liked;

    /** 当前会员是否已收藏 */
    private Boolean collected;
}
