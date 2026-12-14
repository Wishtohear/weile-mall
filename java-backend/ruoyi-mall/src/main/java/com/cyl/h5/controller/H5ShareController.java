package com.cyl.h5.controller;

import com.cyl.h5.config.SecurityUtil;
import com.cyl.manager.mkt.domain.form.ShareLogForm;
import com.cyl.manager.mkt.service.ShareLogService;
import com.cyl.manager.ums.domain.entity.Member;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.exception.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

/**
 * 分享记录Controller（小程序 / H5，S6 任务 6.3 / 6.7）
 *
 * <p>前端 `sheep/api/user.js` 的 url 是 `share/add` 与 `share/list`（无前缀），
 * 会走 `.anyRequest().authenticated()` 被 Spring Security 拦成 401。
 * 因此这里统一挂在 `/h5/share/**`，前端已同步补 `/h5` 前缀（与分销接口一致的处理方式）。
 *
 * <p>职责：
 * <ul>
 *   <li>`POST /h5/share/add`：访客通过分享链接进入 → 记录分享 + 绑定上下级（spread_uid）</li>
 *   <li>`GET /h5/share/list`：我的分享记录（当前会员作为分享者）</li>
 * </ul>
 *
 * @author weile
 */
@RestController
@RequestMapping("/h5/share")
public class H5ShareController {

    @Autowired
    private ShareLogService shareLogService;

    /**
     * 上报分享记录 + 绑定推广关系。
     */
    @PostMapping("/add")
    public AjaxResult add(@RequestBody ShareLogForm form) {
        Member member = SecurityUtil.getLocalMember();
        if (member == null || member.getId() == null) {
            throw new ServiceException("请先登录", 401);
        }
        shareLogService.recordShare(member.getId(), form);
        return AjaxResult.success();
    }

    /**
     * 我的分享记录（当前会员作为分享者）。
     */
    @GetMapping("/list")
    public AjaxResult list(Pageable page) {
        Member member = requiredMember();
        return AjaxResult.successData(shareLogService.myShareLogs(member.getId(), page));
    }

    private Member requiredMember() {
        Member member = SecurityUtil.getLocalMember();
        if (member == null || member.getId() == null) {
            throw new ServiceException("请先登录", 401);
        }
        return member;
    }
}
