package com.cyl.h5.domain.vo;

import lombok.Data;

import java.util.List;

/**
 * 首页聚合数据（{@code GET /no-auth/home/index}）。
 *
 * <p>一次请求返回首屏所需的全部区块，减少小程序首屏请求数（docs/08 §7.1）。
 *
 * <p>与存量 {@link HomeConfigVO} 的区别：后者 {@code banners} 是未解析的 JSON 字符串，
 * 且没有宫格/企业名片/品牌主张等字段，故按 docs/12 D23 决策**新建**本 VO，不复用。
 *
 * @author weile
 */
@Data
public class HomeIndexVO {

    /** 轮播图，解析自 {@code mall.homeBanners} */
    private List<HomeBannerVO> banners;

    /** 功能宫格，解析自 {@code mall.homeMenus} */
    private List<HomeMenuVO> menus;

    /** 视频广告位，解析自 {@code mall.homeVideoPromo} */
    private HomeVideoPromoVO videoPromo;

    /** 企业名片，解析自 {@code mall.companyCard} */
    private CompanyCardVO companyCard;

    /** 品牌主张短句，取自 {@code mall.homeSlogan} */
    private String slogan;

    /** 品牌介绍横卡，解析自 {@code mall.homeIntroVideo} */
    private HomeIntroVideoVO introVideo;
}
