package com.cyl.manager.mkt.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseAudit;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 佣金流水对象 mkt_commission_log
 *
 * @author weile
 */
@Data
@TableName("mkt_commission_log")
public class CommissionLog extends BaseAudit {
    /** 状态：待结算 */
    public static final int STATUS_PENDING = 0;
    /** 状态：可结算 */
    public static final int STATUS_SETTLEABLE = 1;
    /** 状态：已结算 */
    public static final int STATUS_SETTLED = 2;
    /** 状态：已失效 */
    public static final int STATUS_INVALID = 3;

    private Long id;

    /** 分销商id */
    private Long distributorId;

    /** 受益人会员id */
    private Long memberId;

    /** 下单人会员id */
    private Long fromMemberId;

    /** 订单id */
    private Long orderId;

    /** 订单号 */
    @Excel(name = "订单号")
    private String orderNo;

    /** 订单金额 */
    @Excel(name = "订单金额")
    private BigDecimal orderAmount;

    /** 佣金比例 */
    private BigDecimal rate;

    /** 佣金金额 */
    @Excel(name = "佣金金额")
    private BigDecimal amount;

    /** 层级 1/2 */
    private Integer level;

    /** 状态：0待结算 1可结算 2已结算 3已失效 */
    @Excel(name = "状态")
    private Integer status;

    /** 结算时间 */
    private LocalDateTime settleTime;

    /** 备注 */
    @Excel(name = "备注")
    private String remark;
}
