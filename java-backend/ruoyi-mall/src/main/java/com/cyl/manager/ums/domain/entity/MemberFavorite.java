package com.cyl.manager.ums.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会员收藏对象 ums_member_favorite
 *
 * <p>用 {@code bizType} + {@code bizId} 统一支持商品/视频案例/产品介绍收藏，
 * 避免为每类业务建一张收藏表。
 *
 * @author weile
 */
@Data
@TableName("ums_member_favorite")
public class MemberFavorite {
    /** 收藏类型：商品 */
    public static final int BIZ_PRODUCT = 1;
    /** 收藏类型：视频案例 */
    public static final int BIZ_VIDEO = 2;
    /** 收藏类型：产品介绍 */
    public static final int BIZ_PRODUCT_INTRO = 3;

    private Long id;

    /** 会员id */
    private Long memberId;

    /** 业务类型：1商品 2视频案例 3产品介绍 */
    private Integer bizType;

    /** 业务id */
    private Long bizId;

    private LocalDateTime createTime;
}
