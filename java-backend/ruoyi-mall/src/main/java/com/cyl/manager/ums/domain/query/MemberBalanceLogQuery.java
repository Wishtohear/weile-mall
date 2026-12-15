package com.cyl.manager.ums.domain.query;

import lombok.Data;

/**
 * 会员余额流水查询条件（管理端）
 *
 * @author weile
 */
@Data
public class MemberBalanceLogQuery {
    /** 会员id */
    private Long memberId;
    /** 类型：1佣金转入 2其他支出 */
    private Integer type;
}
