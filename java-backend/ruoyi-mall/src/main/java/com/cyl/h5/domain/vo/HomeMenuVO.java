package com.cyl.h5.domain.vo;

import lombok.Data;

/**
 * 首页功能宫格项（中文大标题 + 英文副标题）。
 *
 * <p>对应 {@code sys_config} 中 {@code mall.homeMenus} 数组的元素。
 *
 * @author weile
 */
@Data
public class HomeMenuVO {
    /** 中文标题，如「视频案例」 */
    private String title;
    /** 英文副标题，如「VIDEO CASE STUDIES」 */
    private String subTitle;
    /** 图标地址（完整 URL，可为空） */
    private String icon;
    /** 点击跳转地址 */
    private String url;
    /** 是否高亮 */
    private Boolean highlight;
}
