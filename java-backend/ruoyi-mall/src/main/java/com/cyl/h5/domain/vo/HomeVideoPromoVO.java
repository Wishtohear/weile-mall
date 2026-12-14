package com.cyl.h5.domain.vo;

import lombok.Data;

/**
 * 首页视频广告位。
 *
 * <p>对应 {@code sys_config.config_key = 'mall.homeVideoPromo'} 的 JSON。
 *
 * @author weile
 */
@Data
public class HomeVideoPromoVO {
    /** 封面图（出参为完整 URL） */
    private String cover;
    /** 视频地址（出参为完整 URL；库里存 key） */
    private String videoUrl;
    /** 点击跳转地址，留空表示点击直接播放 */
    private String url;
}
