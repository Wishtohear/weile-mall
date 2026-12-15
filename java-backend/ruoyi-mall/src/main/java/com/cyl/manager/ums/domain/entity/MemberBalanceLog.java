package com.cyl.manager.ums.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员余额流水对象 ums_member_balance_log
 *
 * <p>余额（钱包）每次变动记录一条，用于小程序钱包明细与管理端余额流水查询。
 * 表只有 create_time，不继承 BaseAudit。
 *
 * @author weile
 */
@Data
@TableName("ums_member_balance_log")
public class MemberBalanceLog {
    /** 类型：佣金转入 */
    public static final int TYPE_COMMISSION_TRANSFER = 1;

    private Long id;

    /** 会员id */
    private Long memberId;

    /** 变动金额（正数收入、负数支出） */
    private BigDecimal amount;

    /** 变动后余额 */
    private BigDecimal balanceAfter;

    /** 类型：1佣金转入 2其他支出 */
    private Integer type;

    /** 备注 */
    private String remark;

    /** 变动时间 */
    private LocalDateTime createTime;
}
