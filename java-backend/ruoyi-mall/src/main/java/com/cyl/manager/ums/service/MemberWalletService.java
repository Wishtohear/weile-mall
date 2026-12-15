package com.cyl.manager.ums.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.cyl.manager.ums.domain.entity.MemberAccount;
import com.cyl.manager.ums.domain.entity.MemberBalanceLog;
import com.cyl.manager.ums.domain.query.MemberBalanceLogQuery;
import com.cyl.manager.ums.mapper.MemberAccountMapper;
import com.cyl.manager.ums.mapper.MemberBalanceLogMapper;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.exception.base.BaseException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 会员钱包（余额）Service。
 *
 * <p>余额存 {@code ums_member_account.money_balance}，每次变动写入
 * {@code ums_member_balance_log}；当前入口为「佣金转余额」（V26）。
 *
 * @author weile
 */
@Service
public class MemberWalletService {

    @Autowired
    private MemberAccountMapper memberAccountMapper;
    @Autowired
    private MemberBalanceLogMapper memberBalanceLogMapper;

    /**
     * 查询会员钱包余额（无账户记录返回 0）。
     */
    public BigDecimal getBalance(Long memberId) {
        if (memberId == null) {
            return BigDecimal.ZERO;
        }
        MemberAccount account = memberAccountMapper.selectById(memberId);
        if (account == null || account.getMoneyBalance() == null) {
            return BigDecimal.ZERO;
        }
        return account.getMoneyBalance();
    }

    /**
     * 佣金转入余额：增加钱包余额并记一条流水（佣金扣减由调用方在同一事务内完成）。
     *
     * @param memberId 会员id
     * @param amount   转入金额（正数）
     * @param remark   备注
     * @return 变动后余额
     */
    @Transactional(rollbackFor = Exception.class)
    public BigDecimal creditCommissionTransfer(Long memberId, BigDecimal amount, String remark) {
        if (memberId == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BaseException("转入金额必须大于 0");
        }
        MemberAccount account = memberAccountMapper.selectById(memberId);
        BigDecimal after;
        if (account == null) {
            MemberAccount created = new MemberAccount();
            created.setMemberId(memberId);
            created.setMoneyBalance(amount);
            created.setIntegralBalance(BigDecimal.ZERO);
            created.setTotalIntegralBalance(BigDecimal.ZERO);
            created.setCreateTime(LocalDateTime.now());
            created.setUpdateTime(LocalDateTime.now());
            memberAccountMapper.insert(created);
            after = amount;
        } else {
            BigDecimal before = account.getMoneyBalance() == null ? BigDecimal.ZERO : account.getMoneyBalance();
            after = before.add(amount);
            UpdateWrapper<MemberAccount> uw = new UpdateWrapper<>();
            uw.eq("member_id", memberId);
            uw.set("money_balance", after);
            uw.set("update_time", LocalDateTime.now());
            memberAccountMapper.update(null, uw);
        }
        MemberBalanceLog log = new MemberBalanceLog();
        log.setMemberId(memberId);
        log.setAmount(amount);
        log.setBalanceAfter(after);
        log.setType(MemberBalanceLog.TYPE_COMMISSION_TRANSFER);
        log.setRemark(remark);
        log.setCreateTime(LocalDateTime.now());
        memberBalanceLogMapper.insert(log);
        return after;
    }

    /**
     * 小程序：我的钱包明细（按时间倒序）。
     *
     * @param memberId 会员id
     * @param tab      all 全部 / income 收入（amount>0） / expense 支出（amount<0）
     * @param start    开始时间（可空，yyyy-MM-dd HH:mm:ss）
     * @param end      结束时间（可空）
     */
    public PageImpl<Map<String, Object>> myWalletLogs(Long memberId, String tab,
                                                      String start, String end, Pageable page) {
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        LambdaQueryWrapper<MemberBalanceLog> qw = new LambdaQueryWrapper<>();
        qw.eq(MemberBalanceLog::getMemberId, memberId);
        if ("income".equals(tab)) {
            qw.gt(MemberBalanceLog::getAmount, BigDecimal.ZERO);
        } else if ("expense".equals(tab)) {
            qw.lt(MemberBalanceLog::getAmount, BigDecimal.ZERO);
        }
        if (start != null && !start.isEmpty()) {
            qw.ge(MemberBalanceLog::getCreateTime, parseTime(start));
        }
        if (end != null && !end.isEmpty()) {
            qw.le(MemberBalanceLog::getCreateTime, parseTime(end));
        }
        qw.orderByDesc(MemberBalanceLog::getId);
        List<MemberBalanceLog> rows = memberBalanceLogMapper.selectList(qw);
        long total = rows instanceof Page ? ((Page<?>) rows).getTotal() : rows.size();
        List<Map<String, Object>> views = new ArrayList<>();
        for (MemberBalanceLog row : rows) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", row.getId());
            item.put("amount", row.getAmount());
            item.put("balance_after", row.getBalanceAfter());
            item.put("type", row.getType());
            item.put("event_text", eventText(row.getType()));
            item.put("memo", row.getRemark());
            item.put("create_time", row.getCreateTime() == null ? null
                    : row.getCreateTime().format(TIME_FMT));
            views.add(item);
        }
        return new PageImpl<>(views, page, total);
    }

    private static final java.time.format.DateTimeFormatter TIME_FMT =
            java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private LocalDateTime parseTime(String s) {
        try {
            return LocalDateTime.parse(s.trim(), TIME_FMT);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 会员钱包流水汇总（收入合计、支出合计），供钱包页顶部统计。
     */
    public Map<String, BigDecimal> walletSummary(Long memberId) {
        LambdaQueryWrapper<MemberBalanceLog> qw = new LambdaQueryWrapper<>();
        qw.eq(MemberBalanceLog::getMemberId, memberId);
        List<MemberBalanceLog> rows = memberBalanceLogMapper.selectList(qw);
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;
        for (MemberBalanceLog row : rows) {
            if (row.getAmount() == null) {
                continue;
            }
            if (row.getAmount().compareTo(BigDecimal.ZERO) >= 0) {
                income = income.add(row.getAmount());
            } else {
                expense = expense.add(row.getAmount().abs());
            }
        }
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        map.put("income", income);
        map.put("expense", expense);
        return map;
    }

    /**
     * 管理端：余额流水分页（可按会员/类型筛选）。
     */
    public Map<String, Object> adminList(MemberBalanceLogQuery query, int page, int size) {
        int pageSize = Math.min(Math.max(size, 1), 100);
        int pageNum = Math.max(page, 0);
        PageHelper.startPage(pageNum + 1, pageSize);
        LambdaQueryWrapper<MemberBalanceLog> qw = new LambdaQueryWrapper<>();
        if (query != null) {
            if (query.getMemberId() != null) {
                qw.eq(MemberBalanceLog::getMemberId, query.getMemberId());
            }
            if (query.getType() != null) {
                qw.eq(MemberBalanceLog::getType, query.getType());
            }
        }
        qw.orderByDesc(MemberBalanceLog::getId);
        List<MemberBalanceLog> list = memberBalanceLogMapper.selectList(qw);
        long total = list instanceof Page ? ((Page<?>) list).getTotal() : list.size();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("content", list);
        result.put("totalElements", total);
        result.put("totalPages", pageSize <= 0 ? 1 : (int) Math.ceil((double) total / pageSize));
        result.put("number", pageNum);
        result.put("size", pageSize);
        return result;
    }

    private String eventText(Integer type) {
        if (type != null && type == MemberBalanceLog.TYPE_COMMISSION_TRANSFER) {
            return "佣金转入";
        }
        return "余额变动";
    }
}
