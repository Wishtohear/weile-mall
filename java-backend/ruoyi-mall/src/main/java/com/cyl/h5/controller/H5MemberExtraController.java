package com.cyl.h5.controller;

import com.cyl.h5.config.SecurityUtil;
import com.cyl.manager.ums.domain.entity.MemberApply;
import com.cyl.manager.ums.domain.entity.MemberFavorite;
import com.cyl.manager.ums.service.MemberApplyService;
import com.cyl.manager.ums.service.MemberFavoriteService;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.exception.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 会员中心扩展Controller（小程序）
 *
 * <p>承载收藏、会员申请（企业/门店/代理）。
 *
 * @author weile
 */
@RestController
@RequestMapping("/h5/member")
public class H5MemberExtraController {

    @Autowired
    private MemberFavoriteService memberFavoriteService;
    @Autowired
    private MemberApplyService memberApplyService;
    @Autowired
    private com.cyl.manager.ums.service.MemberWalletService memberWalletService;

    // ------------------------------------------------------------------
    // 钱包（余额）
    // ------------------------------------------------------------------

    /**
     * 钱包余额与明细（V26：佣金转余额入账后的余额与流水）。
     *
     * <p>查询参数：{@code tab=all|income|expense}、{@code start/end}（yyyy-MM-dd HH:mm:ss）、
     * {@code page/size}（0 基）；返回 {@code {balance, income, expense, content, totalElements, totalPages, number, size}}。
     */
    @GetMapping("/wallet")
    public AjaxResult wallet(@RequestParam(required = false) String tab,
                             @RequestParam(required = false) String start,
                             @RequestParam(required = false) String end,
                             Pageable page) {
        Long memberId = requiredMemberId();
        PageImpl<Map<String, Object>> logs = memberWalletService.myWalletLogs(memberId, tab, start, end, page);
        Map<String, BigDecimal> sum = memberWalletService.walletSummary(memberId);
        Map<String, Object> data = new java.util.LinkedHashMap<>();
        data.put("balance", memberWalletService.getBalance(memberId));
        data.put("income", sum.get("income"));
        data.put("expense", sum.get("expense"));
        data.put("content", logs.getContent());
        data.put("totalElements", logs.getTotalElements());
        data.put("totalPages", logs.getTotalPages());
        data.put("number", logs.getNumber());
        data.put("size", logs.getSize());
        return AjaxResult.successData(data);
    }

    // ------------------------------------------------------------------
    // 收藏
    // ------------------------------------------------------------------

    /**
     * 收藏/取消收藏切换。bizType：1商品 2视频案例 3产品介绍。
     */
    @PostMapping("/favorite/toggle")
    public AjaxResult toggleFavorite(@RequestParam Integer bizType, @RequestParam Long bizId) {
        Long memberId = requiredMemberId();
        boolean on = memberFavoriteService.toggle(memberId, bizType, bizId);
        Map<String, Object> data = new HashMap<>();
        data.put("favorited", on);
        data.put("bizType", bizType);
        data.put("bizId", bizId);
        return AjaxResult.successData(data);
    }

    /**
     * 是否已收藏（详情页回显用）。
     */
    @GetMapping("/favorite/check")
    public AjaxResult checkFavorite(@RequestParam Integer bizType, @RequestParam Long bizId) {
        Long memberId = requiredMemberId();
        Map<String, Object> data = new HashMap<>();
        data.put("favorited", memberFavoriteService.isFavorite(memberId, bizType, bizId));
        return AjaxResult.successData(data);
    }

    /**
     * 我的收藏 - 分页（含关联业务标题/主图/价格）。bizType 可空，空则全部。
     */
    @GetMapping("/favorite/page")
    public AjaxResult favoritePage(@RequestParam(required = false) Integer bizType, Pageable page) {
        Long memberId = requiredMemberId();
        List<com.cyl.manager.ums.domain.vo.MemberFavoriteVO> list =
                memberFavoriteService.selectPage(memberId, bizType, page);
        long total = list instanceof com.github.pagehelper.Page
                ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size();
        return AjaxResult.success(new PageImpl<>(list, page, total));
    }

    /**
     * 我的收藏 - 业务id 列表（按收藏时间倒序）。
     */
    @GetMapping("/favorite/ids")
    public AjaxResult favoriteIds(@RequestParam(required = false) Integer bizType) {
        Long memberId = requiredMemberId();
        List<Long> ids = memberFavoriteService.listBizIds(memberId, bizType);
        return AjaxResult.successData(ids);
    }

    // ------------------------------------------------------------------
    // 会员申请
    // ------------------------------------------------------------------

    /**
     * 提交企业/门店/代理申请。
     */
    @PostMapping("/apply/submit")
    public AjaxResult submitApply(@RequestBody MemberApply apply) {
        apply.setMemberId(requiredMemberId());
        memberApplyService.submit(apply);
        return AjaxResult.success("申请已提交，请等待审核");
    }

    /**
     * 我的申请记录。
     */
    @GetMapping("/apply/my")
    public AjaxResult myApply(@RequestParam(required = false) Integer applyType, Pageable page) {
        Long memberId = requiredMemberId();
        List<MemberApply> list = memberApplyService.selectMine(memberId, applyType, page);
        long total = list instanceof com.github.pagehelper.Page
                ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size();
        return AjaxResult.success(new PageImpl<>(list, page, total));
    }

    private Long requiredMemberId() {
        com.cyl.manager.ums.domain.entity.Member member = SecurityUtil.getLocalMember();
        if (member == null || member.getId() == null) {
            throw new ServiceException("请先登录", 401);
        }
        return member.getId();
    }
}
