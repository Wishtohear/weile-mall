package com.cyl.manager.ums.domain.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.TableName;
/**
 * 会员账户表对象 ums_member_account
 *
 * <p>三套账本：
 * <ul>
 *   <li>积分（{@code integralBalance}）——原有，用于积分商城/抵扣</li>
 *   <li>点数（{@code pointBalance}）——参考图「已用点数 / 总点数」，与积分不互通</li>
 *   <li>钱包余额（{@code moneyBalance}）——佣金转余额入账（V26）</li>
 * </ul>
 *
 * @author zcc
 */
@Data
@TableName("ums_member_account")
public class MemberAccount {
    private static final long serialVersionUID = 1L;

    /** MEMBER_ID */
    @TableId(value="member_id", type = IdType.ASSIGN_ID)
    private Long memberId;

    /** 积分余额 */
    @Excel(name = "积分余额")
    private BigDecimal integralBalance;

    /** 历史总共积分 */
    @Excel(name = "历史总共积分")
    private BigDecimal totalIntegralBalance;

    /** 当前可用点数 */
    @Excel(name = "当前可用点数")
    private BigDecimal pointBalance;

    /** 已用点数 */
    @Excel(name = "已用点数")
    private BigDecimal pointUsed;

    /** 累计获得点数 */
    @Excel(name = "累计获得点数")
    private BigDecimal pointTotal;

    /** 钱包余额（元），佣金转余额入账 */
    @Excel(name = "钱包余额")
    private BigDecimal moneyBalance;

    /** 修改时间 */
    private LocalDateTime updateTime;

    /** 创建时间 */
    private LocalDateTime createTime;

}
