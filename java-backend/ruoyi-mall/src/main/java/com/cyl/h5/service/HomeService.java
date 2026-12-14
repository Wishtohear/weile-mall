package com.cyl.h5.service;

import com.alibaba.fastjson.JSON;
import com.cyl.h5.domain.vo.CompanyCardVO;
import com.cyl.h5.domain.vo.HomeBannerVO;
import com.cyl.h5.domain.vo.HomeIndexVO;
import com.cyl.h5.domain.vo.HomeIntroVideoVO;
import com.cyl.h5.domain.vo.HomeMenuVO;
import com.cyl.h5.domain.vo.HomeVideoPromoVO;
import com.ruoyi.common.storage.StorageRouter;
import com.ruoyi.system.service.ISysConfigService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 首页聚合 Service。
 *
 * <p>把散落在 {@code sys_config} 里的首页配置一次性读出来并解析成结构化数据，
 * 供 {@code GET /no-auth/home/index} 使用（docs/08 §7.1、docs/10 任务 2.11）。
 *
 * <p>设计要点：
 * <ul>
 *   <li>配置项缺失或 JSON 非法时**降级为空值**而不是抛异常 —— 首页不能因为一个配置项写坏就白屏</li>
 *   <li>图片/视频字段统一过 {@link StorageRouter#getUrl(String)}，兼容「存 key」与「存完整 URL」两种数据</li>
 * </ul>
 *
 * @author weile
 */
@Service
public class HomeService {

    private static final Logger log = LoggerFactory.getLogger(HomeService.class);

    /** 首页轮播 */
    public static final String CFG_BANNERS = "mall.homeBanners";
    /** 首页功能宫格 */
    public static final String CFG_MENUS = "mall.homeMenus";
    /** 品牌主张 */
    public static final String CFG_SLOGAN = "mall.homeSlogan";
    /** 首页视频广告位 */
    public static final String CFG_VIDEO_PROMO = "mall.homeVideoPromo";
    /** 品牌介绍横卡 */
    public static final String CFG_INTRO_VIDEO = "mall.homeIntroVideo";
    /** 企业名片 */
    public static final String CFG_COMPANY_CARD = "mall.companyCard";

    @Autowired
    private ISysConfigService sysConfigService;
    @Autowired
    private StorageRouter storageRouter;

    /**
     * 组装首页聚合数据。
     */
    public HomeIndexVO buildHomeIndex() {
        HomeIndexVO vo = new HomeIndexVO();
        vo.setBanners(parseBanners(getConfig(CFG_BANNERS)));
        vo.setMenus(parseMenus(getConfig(CFG_MENUS)));
        vo.setSlogan(getConfig(CFG_SLOGAN));
        vo.setVideoPromo(parseVideoPromo(getConfig(CFG_VIDEO_PROMO)));
        vo.setIntroVideo(parseIntroVideo(getConfig(CFG_INTRO_VIDEO)));
        vo.setCompanyCard(parseCompanyCard(getConfig(CFG_COMPANY_CARD)));
        return vo;
    }

    /**
     * 读取单个配置项，缺失返回空串（{@link ISysConfigService#selectConfigByKey} 本身返回 EMPTY）。
     */
    public String getConfig(String configKey) {
        String value = sysConfigService.selectConfigByKey(configKey);
        return value == null ? "" : value;
    }

    private List<HomeBannerVO> parseBanners(String json) {
        List<HomeBannerVO> list = parseArray(json, CFG_BANNERS, HomeBannerVO.class);
        for (HomeBannerVO it : list) {
            it.setImgUrl(storageRouter.getUrl(it.getImgUrl()));
        }
        return list;
    }

    private List<HomeMenuVO> parseMenus(String json) {
        List<HomeMenuVO> list = parseArray(json, CFG_MENUS, HomeMenuVO.class);
        for (HomeMenuVO it : list) {
            it.setIcon(storageRouter.getUrl(it.getIcon()));
        }
        return list;
    }

    private HomeVideoPromoVO parseVideoPromo(String json) {
        HomeVideoPromoVO vo = parseObject(json, CFG_VIDEO_PROMO, HomeVideoPromoVO.class);
        if (vo == null) {
            return new HomeVideoPromoVO();
        }
        vo.setCover(storageRouter.getUrl(vo.getCover()));
        vo.setVideoUrl(storageRouter.getUrl(vo.getVideoUrl()));
        return vo;
    }

    private HomeIntroVideoVO parseIntroVideo(String json) {
        HomeIntroVideoVO vo = parseObject(json, CFG_INTRO_VIDEO, HomeIntroVideoVO.class);
        if (vo == null) {
            return new HomeIntroVideoVO();
        }
        vo.setCover(storageRouter.getUrl(vo.getCover()));
        return vo;
    }

    private CompanyCardVO parseCompanyCard(String json) {
        CompanyCardVO vo = parseObject(json, CFG_COMPANY_CARD, CompanyCardVO.class);
        if (vo == null) {
            return new CompanyCardVO();
        }
        vo.setBrandLogo(storageRouter.getUrl(vo.getBrandLogo()));
        return vo;
    }

    /**
     * 解析 JSON 数组，失败降级为空列表。
     */
    private <T> List<T> parseArray(String json, String configKey, Class<T> clazz) {
        if (StringUtils.isBlank(json)) {
            return new ArrayList<>();
        }
        try {
            List<T> list = JSON.parseArray(json, clazz);
            return list == null ? new ArrayList<>() : list;
        } catch (Exception e) {
            log.warn("[home] 配置 {} 解析失败，已降级为空列表：{}", configKey, e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * 解析 JSON 对象，失败返回 null（调用方负责兜底）。
     */
    private <T> T parseObject(String json, String configKey, Class<T> clazz) {
        if (StringUtils.isBlank(json)) {
            return null;
        }
        try {
            return JSON.parseObject(json, clazz);
        } catch (Exception e) {
            log.warn("[home] 配置 {} 解析失败，已降级为空对象：{}", configKey, e.getMessage());
            return null;
        }
    }
}
