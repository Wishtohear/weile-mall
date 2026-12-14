package com.cyl.h5.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 企业名片（首页展示与微信/电话/导航按钮）。
 *
 * <p>对应 {@code sys_config.config_key = 'mall.companyCard'} 的 JSON，
 * 结构见 docs/07 §7.1。{@code brandLogo} 存 key 或完整 URL，出参统一转为完整地址。
 *
 * @author weile
 */
@Data
public class CompanyCardVO {
    /** 品牌 Logo（出参为完整 URL） */
    private String brandLogo;
    /** 品牌名称，如「威勒」 */
    private String brandName;
    /** 品牌副标，如「全空间·饰面系统」 */
    private String brandSub;
    /** 公司全称 */
    private String companyName;
    /** 联系人 */
    private String contactName;
    /** 联系人职务 */
    private String contactTitle;
    /** 联系电话（「拨打电话」按钮） */
    private String phone;
    /** 营业执照主体名 */
    private String entityName;
    /** 微信号（「复制微信号」按钮） */
    private String wechat;
    /** 纬度（地图导航） */
    private BigDecimal latitude;
    /** 经度（地图导航） */
    private BigDecimal longitude;
    /** 公司地址 */
    private String address;
}
