package com.cyl.manager.mkt.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseAudit;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 分销商对象 ums_distributor
 *
 * @author weile
 */
@Data
@TableName("ums_distributor")
public class Distributor extends BaseAudit {
    /** 状态：待审 */
    public static final int STATUS_PENDING = 0;
    /** 状态：正常 */
    public static final int STATUS_NORMAL = 1;
    /** 状态：冻结 */
    public static final int STATUS_FROZEN = 2;
    /** 状态：拒绝 */
    public static final int STATUS_REJECT = 3;

    private Long id;

    /** 会员id */
    private Long memberId;

    /** 分销等级 */
    @Excel(name = "分销等级")
    private Integer level;

    /** 状态：0待审 1正常 2冻结 3拒绝 */
    @Excel(name = "状态")
    private Integer status;

    /** 真实姓名 */
    @Excel(name = "真实姓名")
    private String realName;

    /** 联系电话 */
    @Excel(name = "联系电话")
    private String phone;

    /** 申请时间 */
    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime applyTime;

    /** 审核人 */
    private Long auditBy;

    /** 审核时间 */
    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;

    /** 审核备注 */
    @Excel(name = "审核备注")
    private String auditRemark;

    /** 累计佣金 */
    @Excel(name = "累计佣金")
    private BigDecimal totalCommission;

    /** 冻结中佣金 */
    @Excel(name = "冻结中佣金")
    private BigDecimal frozenCommission;

    /** 已结算佣金 */
    @Excel(name = "已结算佣金")
    private BigDecimal settledCommission;
}
