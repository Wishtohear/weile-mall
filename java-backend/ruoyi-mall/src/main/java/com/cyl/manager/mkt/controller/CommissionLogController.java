package com.cyl.manager.mkt.controller;

import com.cyl.manager.mkt.domain.entity.CommissionLog;
import com.cyl.manager.mkt.mapper.CommissionLogMapper;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.core.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 佣金流水Controller（管理端）
 *
 * @author weile
 */
@RestController
@RequestMapping("/mkt/commissionLog")
public class CommissionLogController extends BaseController {

    @Autowired
    private CommissionLogMapper commissionLogMapper;

    @PreAuthorize("@ss.hasPermi('mkt:commissionLog:list')")
    @PostMapping("/list")
    public ResponseEntity<PageImpl<CommissionLog>> list(@RequestBody(required = false) CommissionLog query,
                                                        Pageable page) {
        PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<CommissionLog> qw =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        if (query != null && query.getDistributorId() != null) {
            qw.eq("distributor_id", query.getDistributorId());
        }
        if (query != null && query.getMemberId() != null) {
            qw.eq("member_id", query.getMemberId());
        }
        if (query != null && query.getStatus() != null) {
            qw.eq("status", query.getStatus());
        }
        if (query != null && query.getOrderNo() != null && !query.getOrderNo().isEmpty()) {
            qw.like("order_no", query.getOrderNo());
        }
        if (query != null && query.getLevel() != null) {
            qw.eq("level", query.getLevel());
        }
        qw.orderByDesc("id");
        List<CommissionLog> list = commissionLogMapper.selectList(qw);
        long total = list instanceof Page ? ((Page<?>) list).getTotal() : list.size();
        return ResponseEntity.ok(new PageImpl<>(list, page, total));
    }
}
