package com.cyl.manager.ums.controller;

import com.cyl.manager.ums.domain.query.MemberBalanceLogQuery;
import com.cyl.manager.ums.service.MemberWalletService;
import com.ruoyi.common.core.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 会员余额流水 Controller（管理端）
 *
 * @author weile
 */
@RestController
@RequestMapping("/ums/balanceLog")
public class MemberBalanceLogController extends BaseController {

    @Autowired
    private MemberWalletService memberWalletService;

    @PreAuthorize("@ss.hasPermi('ums:balanceLog:list')")
    @PostMapping("/list")
    public ResponseEntity<Map<String, Object>> list(@RequestBody(required = false) MemberBalanceLogQuery query,
                                                    @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(memberWalletService.adminList(query, page, size));
    }
}
