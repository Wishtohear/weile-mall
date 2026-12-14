package com.cyl.h5.domain.vo;

import lombok.Data;

/**
 * 品牌介绍横卡。
 *
 * <p>对应 {@code sys_config.config_key = 'mall.homeIntroVideo'} 的 JSON。
 *
 * @author weile
 */
@Data
public class HomeIntroVideoVO {
    /** 封面图（出参为完整 URL） */
    private String cover;
    /** 标题，如「威勒介绍」 */
    private String title;
    /** 描述副文案 */
    private String desc;
    /** 跳转地址；留空表示点击播放介绍视频 */
    private String url;
}
