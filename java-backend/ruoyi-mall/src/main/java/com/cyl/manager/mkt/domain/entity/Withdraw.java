package com.cyl.manager.mkt.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseAudit;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 提现申请对象 mkt_withdraw
 *
 * @author weile
 */
@Data
@TableName("mkt_withdraw")
public class Withdraw extends BaseAudit {
    /** 状态：待审 */
    public static final int STATUS_PENDING = 0;
    /** 状态：已通过（打款中） */
    public static final int STATUS_APPROVED = 1;
    /** 状态：已打款 */
    public static final int STATUS_PAID = 2;
    /** 状态：拒绝 */
    public static final int STATUS_REJECT = 3;

    private Long id;

    /** 分销商id */
    private Long distributorId;

    /** 会员id */
    private Long memberId;

    /** 提现金额 */
    @Excel(name = "提现金额")
    private BigDecimal amount;

    /** 手续费 */
    @Excel(name = "手续费")
    private BigDecimal fee;

    /** 实际到账金额 */
    @Excel(name = "实际到账")
    private BigDecimal realAmount;

    /** 渠道：1微信零钱 2银行卡 3支付宝 */
    @Excel(name = "渠道")
    private Integer channel;

    /** 收款账户信息 */
    private String accountInfo;

    /** 状态：0待审 1已通过 2已打款 3拒绝 */
    @Excel(name = "状态")
    private Integer status;

    /** 审核人 */
    private Long auditBy;

    /** 审核时间 */
    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;

    /** 审核备注 */
    @Excel(name = "审核备注")
    private String auditRemark;

    /** 支付单号 */
    private String payNo;

    /** 打款时间 */
    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payTime;
}
