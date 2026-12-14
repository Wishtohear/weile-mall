package com.cyl.manager.pms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseAudit;
import lombok.Data;

/**
 * 商品参数对象 pms_product_param
 *
 * <p>用于商品/产品详情页的参数行展示，如「生产时间：20天」「产地：广东」。
 *
 * @author weile
 */
@Data
@TableName("pms_product_param")
public class ProductParam extends BaseAudit {
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 商品id */
    @Excel(name = "商品id")
    private Long productId;

    /** 参数名，如 生产时间 */
    @Excel(name = "参数名")
    private String paramName;

    /** 参数值，如 20天 */
    @Excel(name = "参数值")
    private String paramValue;

    /** 排序，越小越前 */
    @Excel(name = "排序")
    private Integer sort;
}
