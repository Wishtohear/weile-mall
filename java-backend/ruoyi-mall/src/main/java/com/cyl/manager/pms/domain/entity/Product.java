package com.cyl.manager.pms.domain.entity;

import java.math.BigDecimal;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseAudit;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.TableName;
/**
 * 商品信息对象 pms_product
 * 
 * @author zcc
 */
@Data
@TableName("pms_product")
public class Product extends BaseAudit {
    private static final long serialVersionUID = 1L;

    private Long id;

    /** BRAND_ID */
    @Excel(name = "BRAND_ID")
    private Long brandId;

    /** CATEGORY_ID */
    @Excel(name = "CATEGORY_ID")
    private Long categoryId;

    /** 产品类型：1商城商品 2产品介绍（无支付） */
    @Excel(name = "产品类型")
    private Integer productType;

    /** 商品编码 */
    @Excel(name = "商品编码")
    private String outProductId;

    /** NAME */
    @Excel(name = "NAME")
    private String name;

    /** 副标题/卖点短句 */
    @Excel(name = "副标题")
    private String summary;

    /** 主图 */
    @Excel(name = "主图")
    private String pic;

    /** 画册图片，连产品图片限制为5张，以逗号分割 */
    @Excel(name = "画册图片，连产品图片限制为5张，以逗号分割")
    private String albumPics;

    /** 上架状态：0->下架；1->上架 */
    @Excel(name = "上架状态：0->下架；1->上架")
    private Integer publishStatus;

    /** 排序 */
    @Excel(name = "排序")
    private Integer sort;

    /** PRICE */
    @Excel(name = "PRICE")
    private BigDecimal price;

    /** 优惠前价 */
    @Excel(name = "优惠前价")
    private BigDecimal priceOriginal;

    /** 单位 */
    @Excel(name = "单位")
    private String unit;

    /** 商品重量，默认为克 */
    @Excel(name = "商品重量，默认为克")
    private BigDecimal weight;

    /** 商品销售属性，json格式 */
    @Excel(name = "商品销售属性，json格式")
    private String productAttr;

    /** 产品详情网页内容 */
    @Excel(name = "产品详情网页内容")
    private String detailHtml;

    /** 移动端网页详情 */
    @Excel(name = "移动端网页详情")
    private String detailMobileHtml;

    /** 详情视频地址（存 key，展示时生成 URL） */
    @Excel(name = "详情视频")
    private String videoUrl;

    /** 视频封面 */
    @Excel(name = "视频封面")
    private String videoCover;

    /** 品牌名称 */
    @Excel(name = "品牌名称")
    private String brandName;

    /** 商品分类名称 */
    @Excel(name = "商品分类名称")
    private String productCategoryName;

    /** 所属系列（一级分类冗余） */
    @Excel(name = "所属系列")
    private Long seriesId;

}
