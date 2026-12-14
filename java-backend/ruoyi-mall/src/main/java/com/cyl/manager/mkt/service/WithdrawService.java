package com.cyl.manager.mkt.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cyl.manager.mkt.domain.entity.Distributor;
import com.cyl.manager.mkt.domain.entity.Withdraw;
import com.cyl.manager.mkt.mapper.WithdrawMapper;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.exception.base.BaseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 提现Service业务层处理
 *
 * @author weile
 */
@Service
public class WithdrawService {

    /** 提现手续费率：0.6%（首期固定） */
    private static final BigDecimal FEE_RATE = new BigDecimal("0.006");
    /** 最低提现金额 */
    private static final BigDecimal MIN_AMOUNT = new BigDecimal("10.00");

    @Autowired
    private WithdrawMapper withdrawMapper;
    @Autowired
    private com.cyl.manager.mkt.mapper.DistributorMapper distributorMapper;
    @Autowired
    private DistributionService distributionService;

    /**
     * 提现列表（小程序「提现记录」用）。
     */
    public List<Withdraw> myList(Long memberId, Pageable page) {
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        QueryWrapper<Withdraw> qw = new QueryWrapper<>();
        qw.eq("member_id", memberId);
        qw.orderByDesc("id");
        return withdrawMapper.selectList(qw);
    }

    /**
     * 提现规则（金额门槛、手续费率、可提现余额）。
     *
     * <p>可提现余额 = 已结算佣金 − 待审核中的提现（防止重复提交超额提现）。
     */
    public Map<String, Object> rules(Long memberId) {
        Map<String, Object> data = new HashMap<>();
        data.put("minAmount", MIN_AMOUNT);
        data.put("feeRate", FEE_RATE);
        data.put("feeRateText", "0.6%");
        Distributor distributor = distributionService.findByMemberId(memberId);
        BigDecimal settled = distributor == null || distributor.getSettledCommission() == null
                ? BigDecimal.ZERO : distributor.getSettledCommission();
        BigDecimal available = settled.subtract(sumPending(memberId));
        if (available.compareTo(BigDecimal.ZERO) < 0) {
            available = BigDecimal.ZERO;
        }
        data.put("availableAmount", available);
        data.put("channels", new String[]{"微信零钱", "银行卡", "支付宝"});
        return data;
    }

    /**
     * 申请提现。
     *
     * <p>校验：必须是正常状态分销商、金额不低于门槛、不超过已结算佣金。
     * 提交后不直接扣减 `settled_commission`（改为统计"提现中金额"时抵扣），
     * 这样审核拒绝时无需回滚。
     */
    @Transactional(rollbackFor = Exception.class)
    public Withdraw apply(Long memberId, BigDecimal amount, Integer channel, String accountInfo) {
        Distributor distributor = distributionService.findByMemberId(memberId);
        if (distributor == null || distributor.getStatus() == null
                || distributor.getStatus() != Distributor.STATUS_NORMAL) {
            throw new BaseException("您还不是正常状态的分销商，无法提现");
        }
        if (amount == null || amount.compareTo(MIN_AMOUNT) < 0) {
            throw new BaseException("提现金额不能低于 " + MIN_AMOUNT + " 元");
        }
        BigDecimal settled = distributor.getSettledCommission() == null
                ? BigDecimal.ZERO : distributor.getSettledCommission();
        BigDecimal available = settled.subtract(sumPending(memberId));
        if (amount.compareTo(available) > 0) {
            throw new BaseException("提现金额不能超过可提现余额（当前 " + available + " 元）");
        }

        BigDecimal fee = amount.multiply(FEE_RATE).setScale(2, BigDecimal.ROUND_HALF_UP);
        Withdraw withdraw = new Withdraw();
        withdraw.setDistributorId(distributor.getId());
        withdraw.setMemberId(memberId);
        withdraw.setAmount(amount);
        withdraw.setFee(fee);
        withdraw.setRealAmount(amount.subtract(fee));
        withdraw.setChannel(channel == null ? 1 : channel);
        withdraw.setAccountInfo(accountInfo);
        withdraw.setStatus(Withdraw.STATUS_PENDING);
        withdraw.setCreateTime(LocalDateTime.now());
        withdraw.setCreateBy(memberId);
        withdrawMapper.insert(withdraw);
        return withdraw;
    }

    /**
     * 管理端审核提现。
     */
    @Transactional(rollbackFor = Exception.class)
    public int audit(Long id, Integer status, String auditRemark, Long auditBy) {
        if (status == null || (status != Withdraw.STATUS_APPROVED
                && status != Withdraw.STATUS_REJECT)) {
            throw new BaseException("审核结果只能是 1通过 或 3拒绝");
        }
        Withdraw db = withdrawMapper.selectById(id);
        if (db == null) {
            throw new BaseException("提现记录不存在");
        }
        if (db.getStatus() == null || db.getStatus() != Withdraw.STATUS_PENDING) {
            throw new BaseException("该提现申请已处理，不能重复审核");
        }
        // 全局 update-strategy: ignored → 必须用 UpdateWrapper 只 set 变更列
        com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<Withdraw> uw =
                new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
        uw.eq("id", id);
        uw.set("status", status);
        uw.set("audit_by", auditBy);
        uw.set("audit_time", LocalDateTime.now());
        uw.set("update_by", auditBy);
        uw.set("update_time", LocalDateTime.now());
        if (auditRemark != null) {
            uw.set("audit_remark", auditRemark);
        }
        int rows = withdrawMapper.update(null, uw);

        // 审核通过 → 从已结算佣金中扣减
        if (status == Withdraw.STATUS_APPROVED) {
            deductSettled(db.getDistributorId(), db.getAmount());
        }
        return rows;
    }

    /**
     * 确认打款。
     */
    public int markPaid(Long id, String payNo) {
        Withdraw db = withdrawMapper.selectById(id);
        if (db == null) {
            throw new BaseException("提现记录不存在");
        }
        if (db.getStatus() == null || db.getStatus() != Withdraw.STATUS_APPROVED) {
            throw new BaseException("只有审核通过的提现才能确认打款");
        }
        com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<Withdraw> uw =
                new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
        uw.eq("id", id);
        uw.set("status", Withdraw.STATUS_PAID);
        uw.set("pay_no", payNo);
        uw.set("pay_time", LocalDateTime.now());
        uw.set("update_time", LocalDateTime.now());
        return withdrawMapper.update(null, uw);
    }

    /**
     * 管理端提现列表（可按状态筛选）。
     */
    public List<Withdraw> list(Integer status, Pageable page) {
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        QueryWrapper<Withdraw> qw = new QueryWrapper<>();
        if (status != null) {
            qw.eq("status", status);
        }
        qw.orderByDesc("id");
        return withdrawMapper.selectList(qw);
    }

    private BigDecimal sumPending(Long memberId) {
        QueryWrapper<Withdraw> qw = new QueryWrapper<>();
        qw.eq("member_id", memberId);
        qw.eq("status", Withdraw.STATUS_PENDING);
        qw.select("IFNULL(SUM(amount),0) AS total");
        List<Map<String, Object>> rows = withdrawMapper.selectMaps(qw);
        if (rows.isEmpty() || rows.get(0) == null || rows.get(0).get("total") == null) {
            return BigDecimal.ZERO;
        }
        Object v = rows.get(0).get("total");
        return v instanceof BigDecimal ? (BigDecimal) v : new BigDecimal(v.toString());
    }

    private void deductSettled(Long distributorId, BigDecimal amount) {
        if (distributorId == null || amount == null) {
            return;
        }
        Distributor d = distributorMapper.selectById(distributorId);
        if (d == null) {
            return;
        }
        BigDecimal settled = d.getSettledCommission() == null ? BigDecimal.ZERO : d.getSettledCommission();
        BigDecimal after = settled.subtract(amount);
        if (after.compareTo(BigDecimal.ZERO) < 0) {
            after = BigDecimal.ZERO;
        }
        com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<Distributor> uw =
                new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
        uw.eq("id", distributorId);
        uw.set("settled_commission", after);
        uw.set("update_time", LocalDateTime.now());
        distributorMapper.update(null, uw);
    }
}
