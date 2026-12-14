package com.cyl.h5.domain.vo;

import lombok.Data;

/**
 * 首页轮播项。
 *
 * <p>对应 {@code sys_config} 中 {@code mall.homeBanners} 数组的元素。
 *
 * @author weile
 */
@Data
public class HomeBannerVO {
    private Long id;
    /** 图片地址（完整 URL） */
    private String imgUrl;
    /** 点击跳转地址 */
    private String linkUrl;
}
