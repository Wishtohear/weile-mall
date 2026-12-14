package com.cyl.manager.mkt.controller;

import com.cyl.manager.mkt.domain.entity.Withdraw;
import com.cyl.manager.mkt.service.WithdrawService;
import com.github.pagehelper.Page;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 提现管理Controller（管理端）
 *
 * @author weile
 */
@RestController
@RequestMapping("/mkt/withdraw")
public class WithdrawController extends BaseController {

    @Autowired
    private WithdrawService withdrawService;

    @PreAuthorize("@ss.hasPermi('mkt:withdraw:list')")
    @PostMapping("/list")
    public ResponseEntity<PageImpl<Withdraw>> list(@RequestBody(required = false) Withdraw query,
                                                   Pageable page) {
        Integer status = query == null ? null : query.getStatus();
        List<Withdraw> list = withdrawService.list(status, page);
        long total = list instanceof Page ? ((Page<?>) list).getTotal() : list.size();
        return ResponseEntity.ok(new PageImpl<>(list, page, total));
    }

    /**
     * 审核提现：1通过 3拒绝。
     */
    @PreAuthorize("@ss.hasPermi('mkt:withdraw:audit')")
    @Log(title = "提现审核", businessType = BusinessType.UPDATE)
    @PostMapping("/audit")
    public ResponseEntity<Integer> audit(@RequestBody Withdraw body) {
        return ResponseEntity.ok(withdrawService.audit(
                body.getId(), body.getStatus(), body.getAuditRemark(), SecurityUtils.getUserId()));
    }

    /**
     * 确认打款。
     */
    @PreAuthorize("@ss.hasPermi('mkt:withdraw:pay')")
    @Log(title = "提现打款", businessType = BusinessType.UPDATE)
    @PostMapping("/pay")
    public ResponseEntity<Integer> pay(@RequestBody Withdraw body) {
        return ResponseEntity.ok(withdrawService.markPaid(body.getId(), body.getPayNo()));
    }
}
