package com.cyl.h5.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class H5ProductVO {
    private Long id;
    private String pic;
    private String name;
    private BigDecimal price;
    /** 副标题/卖点 */
    private String summary;
    /** 优惠前价 */
    private BigDecimal priceOriginal;
    /** 单位（件/平方） */
    private String unit;
    /** 分类id */
    private Long categoryId;
    /** 所属系列id */
    private Long seriesId;
    /** 产品类型：1商城商品 2产品介绍 */
    private Integer productType;
    /** 商品编码/编号 */
    private String outProductId;
}
