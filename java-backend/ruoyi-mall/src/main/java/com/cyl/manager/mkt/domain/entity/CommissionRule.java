package com.cyl.manager.mkt.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseAudit;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 佣金规则对象 mkt_commission_rule
 *
 * @author weile
 */
@Data
@TableName("mkt_commission_rule")
public class CommissionRule extends BaseAudit {
    private Long id;

    /** 规则名称 */
    @Excel(name = "规则名称")
    private String name;

    /** 适用分销等级，0为默认 */
    @Excel(name = "适用等级")
    private Integer level;

    /** 一级佣金比例，如 0.1000 */
    @Excel(name = "一级佣金比例")
    private BigDecimal rate1;

    /** 二级佣金比例，如 0.0500；为 0 时不产生二级佣金 */
    @Excel(name = "二级佣金比例")
    private BigDecimal rate2;

    /** 计算基数：1按订单实付 2按利润 */
    @Excel(name = "计算基数")
    private Integer calcBase;

    /** 订单完成后N天可结算 */
    @Excel(name = "结算天数")
    private Integer settleDays;

    /** 启用状态：0停用 1启用 */
    @Excel(name = "启用状态")
    private Integer enableStatus;
}
