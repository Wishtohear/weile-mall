package com.cyl.manager.ums.controller;

import com.cyl.manager.ums.domain.entity.MemberApply;
import com.cyl.manager.ums.service.MemberApplyService;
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
 * 会员申请Controller（管理端）
 *
 * <p>承载企业会员 / 门店会员 / 成为代理三类申请的审核。
 *
 * @author weile
 */
@RestController
@RequestMapping("/ums/memberApply")
public class MemberApplyController extends BaseController {

    @Autowired
    private MemberApplyService memberApplyService;

    @PreAuthorize("@ss.hasPermi('ums:memberApply:list')")
    @PostMapping("/list")
    public ResponseEntity<PageImpl<MemberApply>> list(@RequestBody(required = false) MemberApply query,
                                                      Pageable page) {
        Integer applyType = query == null ? null : query.getApplyType();
        Integer auditStatus = query == null ? null : query.getAuditStatus();
        List<MemberApply> list = memberApplyService.selectList(applyType, auditStatus, page);
        long total = list instanceof Page ? ((Page<?>) list).getTotal() : list.size();
        return ResponseEntity.ok(new PageImpl<>(list, page, total));
    }

    @PreAuthorize("@ss.hasPermi('ums:memberApply:list')")
    @GetMapping("/{id}")
    public ResponseEntity<MemberApply> getInfo(@PathVariable Long id) {
        return ResponseEntity.ok(memberApplyService.selectById(id));
    }

    /**
     * 审核：1通过 2拒绝。
     */
    @PreAuthorize("@ss.hasPermi('ums:memberApply:audit')")
    @Log(title = "会员申请审核", businessType = BusinessType.UPDATE)
    @PostMapping("/audit")
    public ResponseEntity<Integer> audit(@RequestBody MemberApply body) {
        return ResponseEntity.ok(memberApplyService.audit(
                body.getId(), body.getAuditStatus(), body.getAuditRemark(), SecurityUtils.getUserId()));
    }
}
