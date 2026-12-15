package com.cyl.manager.mkt.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 分销商信息视图对象（小程序「分销中心」用）
 *
 * <p><b>为什么字段是 snake_case？</b>
 * 小程序 6 个分销页面（`pages/commission/*`）与组件是现成的 Shopro 模板，
 * 模板里直接绑定 `agentInfo.total_income`、`child_order_count_1` 这类 snake_case 名称。
 * 为了**页面零改动**（AGENTS.md R5 复用优先），这里用 `@JsonProperty` 对齐模板字段，
 * 而不是去改 6 个页面的几十处绑定。
 *
 * @author weile
 */
@Data
public class AgentInfoVO {

    /** 分销商id */
    private Long id;

    /** 会员id */
    private Long member_id;

    /** 状态：0待审 1正常 2冻结 3拒绝 */
    private Integer status;

    /** 状态文本，便于页面直接展示 */
    private String status_text;

    /** 分销等级 */
    private Integer level;

    /** 等级信息（模板用 level_info.name / level_info.image） */
    private LevelInfo level_info;

    /** 累计佣金（模板字段名 total_income） */
    private BigDecimal total_income;

    /** 可提现佣金（我的佣金） */
    private BigDecimal commission;

    /** 冻结中佣金 */
    private BigDecimal frozen_commission;

    /** 已结算佣金 */
    private BigDecimal settled_commission;

    /** 自购订单数 */
    private Integer child_order_count_0;
    /** 一级订单数 */
    private Integer child_order_count_1;
    /** 二级订单数（二级佣金流水对应订单，按 order_id 去重） */
    private Integer child_order_count_2;
    /** 团队订单总数（一级 + 二级） */
    private Integer child_order_count_all;

    /** 自购订单金额 */
    private BigDecimal child_order_money_0;
    /** 一级订单金额 */
    private BigDecimal child_order_money_1;
    /** 二级订单金额 */
    private BigDecimal child_order_money_2;
    /** 团队订单总金额（一级 + 二级） */
    private BigDecimal child_order_money_all;

    /** 团队人数（一级 + 二级） */
    private Integer team_count;

    /** 团队下级人数：一级（我的团队页展示用） */
    private Integer child_user_count_1;
    /** 团队下级人数：二级（一级下线的下线，排除当前会员与一级下线） */
    private Integer child_user_count_2;
    /** 团队下级人数：合计 */
    private Integer child_user_count_all;
    /** 团队分销商人数：一级 */
    private Integer child_agent_count_1;
    /** 团队分销商人数：二级 */
    private Integer child_agent_count_2;
    /** 团队分销商人数：合计 */
    private Integer child_agent_count_all;

    /** 真实姓名 */
    private String real_name;

    /** 联系电话 */
    private String phone;

    /** 申请时间 */
    private String apply_time;

    /** 审核备注（拒绝原因） */
    private String audit_remark;

    /**
     * 等级信息。首期不建等级表，用固定文案占位，
     * 保证模板 `agentInfo.level_info?.name` 有值可显示。
     */
    @Data
    public static class LevelInfo {
        private String name;
        private String image;
    }
}
