package com.cyl.manager.mkt.controller;

import com.cyl.manager.mkt.domain.entity.CommissionLog;
import com.cyl.manager.mkt.domain.entity.CommissionRule;
import com.cyl.manager.mkt.domain.entity.Distributor;
import com.cyl.manager.mkt.domain.entity.Withdraw;
import com.cyl.manager.mkt.mapper.CommissionLogMapper;
import com.cyl.manager.mkt.mapper.CommissionRuleMapper;
import com.cyl.manager.mkt.mapper.DistributorMapper;
import com.cyl.manager.mkt.service.DistributionService;
import com.cyl.manager.mkt.service.WithdrawService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.exception.base.BaseException;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 分销管理Controller（管理端）
 *
 * <p>接口风格跟随商城域：分页 {@code page}/{@code size}（0 基），
 * 响应 {@code content}/{@code totalElements}。
 *
 * @author weile
 */
@RestController
@RequestMapping("/mkt/distributor")
public class DistributorController extends BaseController {

    @Autowired
    private DistributorMapper distributorMapper;
    @Autowired
    private DistributionService distributionService;

    @PreAuthorize("@ss.hasPermi('mkt:distributor:list')")
    @PostMapping("/list")
    public ResponseEntity<PageImpl<Distributor>> list(@RequestBody(required = false) Distributor query,
                                                      Pageable page) {
        PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Distributor> qw =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        if (query != null && query.getStatus() != null) {
            qw.eq("status", query.getStatus());
        }
        if (query != null && query.getMemberId() != null) {
            qw.eq("member_id", query.getMemberId());
        }
        qw.orderByDesc("id");
        List<Distributor> list = distributorMapper.selectList(qw);
        long total = list instanceof Page ? ((Page<?>) list).getTotal() : list.size();
        return ResponseEntity.ok(new PageImpl<>(list, page, total));
    }

    @PreAuthorize("@ss.hasPermi('mkt:distributor:query')")
    @GetMapping("/{id}")
    public ResponseEntity<Distributor> getInfo(@PathVariable Long id) {
        return ResponseEntity.ok(distributorMapper.selectById(id));
    }

    /**
     * 审核分销商申请：1通过 3拒绝。
     */
    @PreAuthorize("@ss.hasPermi('mkt:distributor:audit')")
    @Log(title = "分销商审核", businessType = BusinessType.UPDATE)
    @PostMapping("/audit")
    public ResponseEntity<Integer> audit(@RequestBody Distributor body) {
        if (body.getId() == null) {
            throw new BaseException("请指定分销商id");
        }
        Integer status = body.getStatus();
        if (status == null || (status != Distributor.STATUS_NORMAL && status != Distributor.STATUS_REJECT)) {
            throw new BaseException("审核结果只能是 1通过 或 3拒绝");
        }
        Distributor db = distributorMapper.selectById(body.getId());
        if (db == null) {
            throw new BaseException("分销商不存在");
        }
        if (db.getStatus() != null && db.getStatus() != Distributor.STATUS_PENDING) {
            throw new BaseException("该申请已审核，不能重复审核");
        }
        // 注意：本项目 mybatis-plus 配了 update-strategy: ignored，
        // 用 updateById 传部分字段的对象会把未赋值字段写成 null，
        // 导致 member_id 等非空列报错。所有部分更新统一用 UpdateWrapper 显式 set。
        com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<Distributor> uw =
                new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
        uw.eq("id", body.getId());
        uw.set("status", status);
        uw.set("audit_by", SecurityUtils.getUserId());
        uw.set("audit_time", LocalDateTime.now());
        uw.set("update_by", SecurityUtils.getUserId());
        uw.set("update_time", LocalDateTime.now());
        if (body.getAuditRemark() != null) {
            uw.set("audit_remark", body.getAuditRemark());
        }
        return ResponseEntity.ok(distributorMapper.update(null, uw));
    }

    /**
     * 冻结 / 解冻。
     */
    @PreAuthorize("@ss.hasPermi('mkt:distributor:status')")
    @Log(title = "分销商状态", businessType = BusinessType.UPDATE)
    @PostMapping("/status")
    public ResponseEntity<Integer> changeStatus(@RequestBody Distributor body) {
        if (body.getId() == null || body.getStatus() == null) {
            throw new BaseException("请指定分销商id与目标状态");
        }
        Integer status = body.getStatus();
        if (status != Distributor.STATUS_NORMAL && status != Distributor.STATUS_FROZEN) {
            throw new BaseException("状态只能在 1正常 / 2冻结 之间切换");
        }
        com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<Distributor> uw =
                new com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper<>();
        uw.eq("id", body.getId());
        uw.set("status", status);
        uw.set("update_by", SecurityUtils.getUserId());
        uw.set("update_time", LocalDateTime.now());
        return ResponseEntity.ok(distributorMapper.update(null, uw));
    }
}
