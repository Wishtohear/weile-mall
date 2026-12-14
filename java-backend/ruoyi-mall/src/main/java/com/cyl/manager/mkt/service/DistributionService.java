package com.cyl.manager.mkt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cyl.manager.mkt.domain.entity.CommissionLog;
import com.cyl.manager.mkt.domain.entity.CommissionRule;
import com.cyl.manager.mkt.domain.entity.Distributor;
import com.cyl.manager.mkt.domain.entity.Withdraw;
import com.cyl.manager.mkt.domain.vo.AgentInfoVO;
import com.cyl.manager.mkt.mapper.CommissionLogMapper;
import com.cyl.manager.mkt.mapper.CommissionRuleMapper;
import com.cyl.manager.mkt.mapper.DistributorMapper;
import com.cyl.manager.mkt.mapper.WithdrawMapper;
import com.cyl.manager.ums.domain.entity.Member;
import com.cyl.manager.ums.mapper.MemberMapper;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.exception.base.BaseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 分销Service业务层处理（小程序端）
 *
 * @author weile
 */
@Service
public class DistributionService {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private DistributorMapper distributorMapper;
    @Autowired
    private CommissionLogMapper commissionLogMapper;
    @Autowired
    private CommissionRuleMapper commissionRuleMapper;
    @Autowired
    private WithdrawMapper withdrawMapper;
    @Autowired
    private MemberMapper memberMapper;
    @Autowired
    private com.cyl.manager.oms.mapper.OrderMapper orderMapper;

    // ------------------------------------------------------------------
    // 分销商信息
    // ------------------------------------------------------------------

    /**
     * 查询当前会员的分销商信息（不含统计数据），未申请过返回 null。
     */
    public Distributor findByMemberId(Long memberId) {
        LambdaQueryWrapper<Distributor> qw = new LambdaQueryWrapper<>();
        qw.eq(Distributor::getMemberId, memberId);
        return distributorMapper.selectOne(qw);
    }

    /**
     * 分销中心首页数据：佣金、团队订单、团队人数等。
     *
     * @param memberId 当前会员id
     * @param nickname 昵称（模板展示用，可空）
     * @param avatar   头像（模板展示用，可空）
     */
    public AgentInfoVO buildAgentInfo(Long memberId, String nickname, String avatar) {
        Distributor distributor = findByMemberId(memberId);
        AgentInfoVO vo = new AgentInfoVO();
        vo.setMember_id(memberId);
        vo.setChild_order_count_0(0);
        vo.setChild_order_count_1(0);
        vo.setChild_order_count_2(0);
        vo.setChild_order_count_all(0);
        vo.setChild_order_money_0(BigDecimal.ZERO);
        vo.setChild_order_money_1(BigDecimal.ZERO);
        vo.setChild_order_money_2(BigDecimal.ZERO);
        vo.setChild_order_money_all(BigDecimal.ZERO);
        vo.setTeam_count(0);

        if (distributor == null) {
            // 未申请：status 用 -1，前端据此显示"去申请"
            vo.setStatus(-1);
            vo.setStatus_text("未申请");
            vo.setTotal_income(BigDecimal.ZERO);
            vo.setCommission(BigDecimal.ZERO);
            vo.setFrozen_commission(BigDecimal.ZERO);
            vo.setSettled_commission(BigDecimal.ZERO);
            return vo;
        }

        vo.setId(distributor.getId());
        vo.setStatus(distributor.getStatus());
        vo.setStatus_text(statusText(distributor.getStatus()));
        vo.setLevel(distributor.getLevel());
        vo.setReal_name(distributor.getRealName());
        vo.setPhone(distributor.getPhone());
        vo.setAudit_remark(distributor.getAuditRemark());
        if (distributor.getApplyTime() != null) {
            vo.setApply_time(distributor.getApplyTime().format(TIME_FMT));
        }
        vo.setTotal_income(nullToZero(distributor.getTotalCommission()));
        vo.setFrozen_commission(nullToZero(distributor.getFrozenCommission()));
        vo.setSettled_commission(nullToZero(distributor.getSettledCommission()));

        // 可提现佣金 = 已结算 - 已提现（含待审与已通过）
        BigDecimal withdrawSum = sumWithdrawing(memberId);
        vo.setCommission(nullToZero(distributor.getSettledCommission()).subtract(withdrawSum));

        AgentInfoVO.LevelInfo levelInfo = new AgentInfoVO.LevelInfo();
        levelInfo.setName("分销商");
        vo.setLevel_info(levelInfo);

        // 团队人数：直接用 ums_member.spread_uid 统计一级下线
        QueryWrapper<Member> memberQw = new QueryWrapper<>();
        memberQw.eq("spread_uid", memberId);
        int teamCount = memberMapper.selectCount(memberQw).intValue();
        vo.setTeam_count(teamCount);
        vo.setChild_user_count_1(teamCount);
        vo.setChild_user_count_2(0);
        vo.setChild_user_count_all(teamCount);

        // 团队分销商人数（一级下线中已成为正常分销商的人数，首期不做二级）
        int agentCount = 0;
        if (teamCount > 0) {
            QueryWrapper<Member> childQw = new QueryWrapper<>();
            childQw.select("id").eq("spread_uid", memberId);
            List<Object> childIds = memberMapper.selectObjs(childQw);
            if (childIds != null && !childIds.isEmpty()) {
                QueryWrapper<Distributor> distQw = new QueryWrapper<>();
                distQw.in("member_id", childIds);
                distQw.eq("status", Distributor.STATUS_NORMAL);
                agentCount = distributorMapper.selectCount(distQw).intValue();
            }
        }
        vo.setChild_agent_count_1(agentCount);
        vo.setChild_agent_count_2(0);
        vo.setChild_agent_count_all(agentCount);

        // 订单/金额统计：从佣金流水汇总（首期只统计一级）
        fillOrderStatistics(vo, distributor.getId());
        return vo;
    }

    /**
     * 从佣金流水汇总团队订单数与金额。
     */
    private void fillOrderStatistics(AgentInfoVO vo, Long distributorId) {
        QueryWrapper<CommissionLog> qw = new QueryWrapper<>();
        qw.eq("distributor_id", distributorId);
        qw.select("IFNULL(COUNT(DISTINCT order_id),0) AS cnt",
                "IFNULL(SUM(order_amount),0) AS money",
                "IFNULL(SUM(amount),0) AS commission");
        List<Map<String, Object>> rows = commissionLogMapper.selectMaps(qw);
        if (rows.isEmpty() || rows.get(0) == null) {
            return;
        }
        Map<String, Object> row = rows.get(0);
        int cnt = toInt(row.get("cnt"));
        BigDecimal money = toDecimal(row.get("money"));
        vo.setChild_order_count_1(cnt);
        vo.setChild_order_count_all(cnt);
        vo.setChild_order_money_1(money);
        vo.setChild_order_money_all(money);
    }

    private BigDecimal sumWithdrawing(Long memberId) {
        // 只统计「待审核」的提现：审核通过时 WithdrawService.audit 已从 settled_commission 扣减，
        // 若把 approved 也算进来会重复扣减导致可提现余额偏小（对账不平）。
        QueryWrapper<Withdraw> qw = new QueryWrapper<>();
        qw.eq("member_id", memberId);
        qw.eq("status", Withdraw.STATUS_PENDING);
        qw.select("IFNULL(SUM(amount),0) AS total");
        List<Map<String, Object>> rows = withdrawMapper.selectMaps(qw);
        if (rows.isEmpty() || rows.get(0) == null) {
            return BigDecimal.ZERO;
        }
        return toDecimal(rows.get(0).get("total"));
    }

    // ------------------------------------------------------------------
    // 申请
    // ------------------------------------------------------------------

    /**
     * 提交分销商申请。
     *
     * <p>允许在「未申请 / 被拒绝」状态下提交；已通过或待审时拒绝重复提交。
     */
    public int apply(Long memberId, String realName, String phone) {
        Distributor exists = findByMemberId(memberId);
        if (exists != null) {
            Integer status = exists.getStatus();
            if (status != null && status == Distributor.STATUS_PENDING) {
                throw new BaseException("您的申请正在审核中，请耐心等待");
            }
            if (status != null && status == Distributor.STATUS_NORMAL) {
                throw new BaseException("您已是分销商，无需重复申请");
            }
            if (status != null && status == Distributor.STATUS_FROZEN) {
                throw new BaseException("您的分销账号已被冻结，请联系客服");
            }
            // 被拒绝 → 允许重新提交
            // 注意：全局 update-strategy: ignored，updateById 会把未赋值字段写 null，
            // 因此这里用 UpdateWrapper 只 set 需要变的列。
            com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<Distributor> uw =
                    new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
            uw.eq("id", exists.getId());
            uw.set("status", Distributor.STATUS_PENDING);
            uw.set("real_name", realName);
            uw.set("phone", phone);
            uw.set("apply_time", LocalDateTime.now());
            uw.set("update_time", LocalDateTime.now());
            // 重新提交时清空上一轮审核信息
            uw.set("audit_by", null);
            uw.set("audit_time", null);
            uw.set("audit_remark", null);
            return distributorMapper.update(null, uw);
        }

        Distributor distributor = new Distributor();
        distributor.setMemberId(memberId);
        distributor.setLevel(1);
        distributor.setStatus(Distributor.STATUS_PENDING);
        distributor.setRealName(realName);
        distributor.setPhone(phone);
        distributor.setApplyTime(LocalDateTime.now());
        distributor.setTotalCommission(BigDecimal.ZERO);
        distributor.setFrozenCommission(BigDecimal.ZERO);
        distributor.setSettledCommission(BigDecimal.ZERO);
        distributor.setCreateTime(LocalDateTime.now());
        distributor.setCreateBy(memberId);
        return distributorMapper.insert(distributor);
    }

    // ------------------------------------------------------------------
    // 佣金流水
    // ------------------------------------------------------------------

    /**
     * 佣金明细（模板 commission-log 用，字段名 snake_case）。
     */
    public List<CommissionLog> myCommissionLogs(Long memberId, Pageable page) {
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        LambdaQueryWrapper<CommissionLog> qw = new LambdaQueryWrapper<>();
        qw.eq(CommissionLog::getMemberId, memberId);
        qw.orderByDesc(CommissionLog::getId);
        return commissionLogMapper.selectList(qw);
    }

    /**
     * 分销订单（模板 order 用）。
     */
    public List<CommissionLog> myCommissionOrders(Long memberId, Pageable page) {
        return myCommissionOrders(memberId, page, null);
    }

    /**
     * 分销订单（按模板 tab 过滤）。
     *
     * @param type all=全部；yes=已计入（可结算/已结算）；back=已扣除（已失效）；cancel=已取消（首期无数据）
     */
    public List<CommissionLog> myCommissionOrders(Long memberId, Pageable page, String type) {
        if ("cancel".equals(type)) {
            // 首期不存在「已取消」状态；直接返回空，避免 PageHelper 线程变量泄漏
            return new java.util.ArrayList<>();
        }
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        LambdaQueryWrapper<CommissionLog> qw = new LambdaQueryWrapper<>();
        qw.eq(CommissionLog::getMemberId, memberId);
        if ("yes".equals(type)) {
            qw.in(CommissionLog::getStatus, CommissionLog.STATUS_SETTLEABLE, CommissionLog.STATUS_SETTLED);
        } else if ("back".equals(type)) {
            qw.eq(CommissionLog::getStatus, CommissionLog.STATUS_INVALID);
        }
        qw.orderByDesc(CommissionLog::getId);
        return commissionLogMapper.selectList(qw);
    }

    /**
     * 按订单实付金额计算一级佣金。
     *
     * @param memberId    下单会员
     * @param orderId     订单id
     * @param orderNo     订单号
     * @param orderAmount 订单实付金额
     * @return 生成的佣金流水；若无上级或无有效规则则不生成，返回 null
     */
    @Transactional(rollbackFor = Exception.class)
    public CommissionLog createCommissionForOrder(Long memberId, Long orderId, String orderNo,
                                                 BigDecimal orderAmount) {
        // 幂等：同一订单只生成一条一级佣金流水（订单完成可能被「确认收货」与定时任务各触发一次）
        if (orderId != null) {
            LambdaQueryWrapper<CommissionLog> existQw = new LambdaQueryWrapper<>();
            existQw.eq(CommissionLog::getOrderId, orderId);
            existQw.eq(CommissionLog::getLevel, 1);
            existQw.last("LIMIT 1");
            CommissionLog exists = commissionLogMapper.selectOne(existQw);
            if (exists != null) {
                return exists;
            }
        }
        Member buyer = memberMapper.selectById(memberId);
        if (buyer == null || buyer.getSpreadUid() == null || buyer.getSpreadUid() == 0L) {
            return null;
        }
        Long parentId = buyer.getSpreadUid();
        Distributor parent = findByMemberId(parentId);
        if (parent == null || parent.getStatus() == null
                || parent.getStatus() != Distributor.STATUS_NORMAL) {
            return null;
        }
        CommissionRule rule = matchRule(parent.getLevel());
        if (rule == null || rule.getRate1() == null
                || rule.getRate1().compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        BigDecimal base = orderAmount == null ? BigDecimal.ZERO : orderAmount;
        BigDecimal amount = base.multiply(rule.getRate1()).setScale(2, BigDecimal.ROUND_HALF_UP);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }

        CommissionLog log = new CommissionLog();
        log.setDistributorId(parent.getId());
        log.setMemberId(parentId);
        log.setFromMemberId(memberId);
        log.setOrderId(orderId);
        log.setOrderNo(orderNo);
        log.setOrderAmount(base);
        log.setRate(rule.getRate1());
        log.setAmount(amount);
        log.setLevel(1);
        log.setStatus(CommissionLog.STATUS_PENDING);
        log.setCreateTime(LocalDateTime.now());
        log.setCreateBy(memberId);
        commissionLogMapper.insert(log);

        // 累计佣金与冻结佣金同时增加
        updateCommissionAmount(parent, amount);
        return log;
    }

    private void updateCommissionAmount(Distributor parent, BigDecimal amount) {
        com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<Distributor> uw =
                new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
        uw.eq("id", parent.getId());
        uw.set("total_commission", nullToZero(parent.getTotalCommission()).add(amount));
        uw.set("frozen_commission", nullToZero(parent.getFrozenCommission()).add(amount));
        uw.set("update_time", LocalDateTime.now());
        distributorMapper.update(null, uw);
    }

    /**
     * 匹配佣金规则：优先等级匹配，其次默认规则（level=0）。
     */
    public CommissionRule matchRule(Integer level) {
        if (level != null) {
            LambdaQueryWrapper<CommissionRule> qw = new LambdaQueryWrapper<>();
            qw.eq(CommissionRule::getLevel, level);
            qw.eq(CommissionRule::getEnableStatus, 1);
            qw.orderByDesc(CommissionRule::getId);
            qw.last("LIMIT 1");
            CommissionRule rule = commissionRuleMapper.selectOne(qw);
            if (rule != null) {
                return rule;
            }
        }
        LambdaQueryWrapper<CommissionRule> dq = new LambdaQueryWrapper<>();
        dq.eq(CommissionRule::getLevel, 0);
        dq.eq(CommissionRule::getEnableStatus, 1);
        dq.orderByDesc(CommissionRule::getId);
        dq.last("LIMIT 1");
        return commissionRuleMapper.selectOne(dq);
    }

    // ------------------------------------------------------------------
    // 佣金结算（定时任务调用）
    // ------------------------------------------------------------------

    /**
     * 将过售后期（订单完成后 N 天）的待结算佣金转为可结算。
     *
     * <p>规则：
     * <ul>
     *   <li>仅处理 {@code status=0 待结算} 的流水；</li>
     *   <li>订单完成时间（{@code oms_order.receive_time}）+ {@code settle_days} ≤ 当前时间；</li>
     *   <li>转状态为 1 可结算，并记录 {@code settle_time}，同时把分销商的
     *       {@code frozen_commission → settled_commission} 平移；</li>
     *   <li>失败/异常不影响其它流水（逐条独立提交）。</li>
     * </ul>
     *
     * @return 本次转为可结算的流水条数
     */
    @Transactional(rollbackFor = Exception.class)
    public int settleDueCommissions() {
        // 待结算流水 + 对应订单完成时间
        QueryWrapper<CommissionLog> qw = new QueryWrapper<>();
        qw.eq("status", CommissionLog.STATUS_PENDING);
        qw.isNotNull("order_id");
        List<CommissionLog> pending = commissionLogMapper.selectList(qw);
        if (pending.isEmpty()) {
            return 0;
        }

        // 一次性取订单完成时间
        List<Long> orderIds = pending.stream().map(CommissionLog::getOrderId)
                .distinct().collect(Collectors.toList());
        Map<Long, LocalDateTime> receiveTimeMap = new java.util.HashMap<>();
        for (Long orderId : orderIds) {
            com.cyl.manager.oms.domain.entity.Order order = orderMapper.selectById(orderId);
            if (order != null) {
                LocalDateTime time = order.getReceiveTime() != null
                        ? order.getReceiveTime() : order.getUpdateTime();
                if (time != null) {
                    receiveTimeMap.put(orderId, time);
                }
            }
        }

        int settledCount = 0;
        LocalDateTime now = LocalDateTime.now();
        for (CommissionLog log : pending) {
            LocalDateTime finishTime = receiveTimeMap.get(log.getOrderId());
            if (finishTime == null) {
                continue;
            }
            int settleDays = resolveSettleDays(log.getDistributorId());
            if (finishTime.plusDays(settleDays).isAfter(now)) {
                continue;
            }
            // 状态 0 → 1，记录 settle_time
            com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<CommissionLog> uw =
                    new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
            uw.eq("id", log.getId());
            uw.eq("status", CommissionLog.STATUS_PENDING);
            uw.set("status", CommissionLog.STATUS_SETTLEABLE);
            uw.set("settle_time", now);
            uw.set("update_time", now);
            int rows = commissionLogMapper.update(null, uw);
            if (rows > 0) {
                // 分销商冻结 → 可结算
                shiftFrozenToSettled(log.getDistributorId(), log.getAmount());
                settledCount++;
            }
        }
        return settledCount;
    }

    /**
     * 取分销商对应等级的结算天数（缺省 15 天）。
     */
    private int resolveSettleDays(Long distributorId) {
        Distributor distributor = distributorId == null ? null : distributorMapper.selectById(distributorId);
        CommissionRule rule = matchRule(distributor == null ? null : distributor.getLevel());
        if (rule == null || rule.getSettleDays() == null || rule.getSettleDays() <= 0) {
            return 15;
        }
        return rule.getSettleDays();
    }

    /**
     * 分销商佣金：frozen_commission 减少、settled_commission 增加（不可为负）。
     */
    private void shiftFrozenToSettled(Long distributorId, BigDecimal amount) {
        if (distributorId == null || amount == null) {
            return;
        }
        Distributor d = distributorMapper.selectById(distributorId);
        if (d == null) {
            return;
        }
        BigDecimal frozen = nullToZero(d.getFrozenCommission()).subtract(amount);
        if (frozen.compareTo(BigDecimal.ZERO) < 0) {
            frozen = BigDecimal.ZERO;
        }
        BigDecimal settled = nullToZero(d.getSettledCommission()).add(amount);
        com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<Distributor> uw =
                new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
        uw.eq("id", distributorId);
        uw.set("frozen_commission", frozen);
        uw.set("settled_commission", settled);
        uw.set("update_time", LocalDateTime.now());
        distributorMapper.update(null, uw);
    }

    // ------------------------------------------------------------------
    // 佣金转余额
    // ------------------------------------------------------------------

    /**
     * 佣金转余额。
     *
     * <p>首期简化：把「已结算佣金」标记为已划转并清零，
     * 真正的余额入账在会员钱包体系（属后续批次）。
     *
     * @param memberId 会员id
     * @param amount   划转金额
     */
    @Transactional(rollbackFor = Exception.class)
    public void transferToBalance(Long memberId, BigDecimal amount) {
        Distributor distributor = findByMemberId(memberId);
        if (distributor == null || distributor.getStatus() == null
                || distributor.getStatus() != Distributor.STATUS_NORMAL) {
            throw new BaseException("您还不是正常状态的分销商");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BaseException("划转金额必须大于 0");
        }
        BigDecimal settled = nullToZero(distributor.getSettledCommission());
        if (amount.compareTo(settled) > 0) {
            throw new BaseException("划转金额不能超过可结算佣金（当前 " + settled + " 元）");
        }
        // 用 UpdateWrapper 避免把未赋值列写成 null（全局 update-strategy: ignored）
        com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<Distributor> uw =
                new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
        uw.eq("id", distributor.getId());
        uw.set("settled_commission", settled.subtract(amount));
        uw.set("update_time", LocalDateTime.now());
        distributorMapper.update(null, uw);
    }

    private static String statusText(Integer status) {
        if (status == null) {
            return "未知";
        }
        switch (status) {
            case Distributor.STATUS_PENDING:
                return "待审核";
            case Distributor.STATUS_NORMAL:
                return "正常";
            case Distributor.STATUS_FROZEN:
                return "已冻结";
            case Distributor.STATUS_REJECT:
                return "已拒绝";
            default:
                return "未知";
        }
    }

    private static BigDecimal nullToZero(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    private static int toInt(Object o) {
        if (o == null) {
            return 0;
        }
        if (o instanceof Number) {
            return ((Number) o).intValue();
        }
        return Integer.parseInt(o.toString());
    }

    private static BigDecimal toDecimal(Object o) {
        if (o == null) {
            return BigDecimal.ZERO;
        }
        if (o instanceof BigDecimal) {
            return (BigDecimal) o;
        }
        return new BigDecimal(o.toString());
    }
}
