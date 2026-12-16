package com.cyl.manager.mkt.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cyl.manager.mkt.domain.entity.ShareLog;
import com.cyl.manager.mkt.mapper.ShareLogMapper;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分享记录Controller（管理端，docs/20 缺口补齐）
 *
 * <p>只读接口：分享埋点由 {@link com.cyl.manager.mkt.service.ShareLogService#recordShare} 写入，
 * 管理端仅做查询与导出，不提供增删改。
 *
 * @author weile
 */
@RestController
@RequestMapping("/mkt/shareLog")
public class ShareLogController extends BaseController {

    @Autowired
    private ShareLogMapper shareLogMapper;

    /**
     * 分享记录分页列表（商城域分页：page 0 基 + size）。
     */
    @PreAuthorize("@ss.hasPermi('mkt:shareLog:list')")
    @PostMapping("/list")
    public ResponseEntity<PageImpl<ShareLog>> list(@RequestBody(required = false) ShareLog query,
                                                   Pageable page) {
        PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        List<ShareLog> list = shareLogMapper.selectList(buildQuery(query));
        long total = list instanceof Page ? ((Page<?>) list).getTotal() : list.size();
        return ResponseEntity.ok(new PageImpl<>(list, page, total));
    }

    /**
     * 导出分享记录（按与列表相同的筛选条件）。
     */
    @PreAuthorize("@ss.hasPermi('mkt:shareLog:export')")
    @Log(title = "分享记录", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public ResponseEntity<String> export(ShareLog query) {
        List<ShareLog> list = shareLogMapper.selectList(buildQuery(query));
        ExcelUtil<ShareLog> util = new ExcelUtil<>(ShareLog.class);
        return ResponseEntity.ok(util.writeExcel(list, "分享记录"));
    }

    private QueryWrapper<ShareLog> buildQuery(ShareLog query) {
        QueryWrapper<ShareLog> qw = new QueryWrapper<>();
        if (query != null) {
            if (query.getMemberId() != null) {
                qw.eq("member_id", query.getMemberId());
            }
            if (query.getOpenMemberId() != null) {
                qw.eq("open_member_id", query.getOpenMemberId());
            }
            if (StringUtils.isNotBlank(query.getPageType())) {
                qw.eq("page_type", query.getPageType());
            }
            if (StringUtils.isNotBlank(query.getPlatform())) {
                qw.eq("platform", query.getPlatform());
            }
            if (StringUtils.isNotBlank(query.getFromType())) {
                qw.eq("from_type", query.getFromType());
            }
            if (StringUtils.isNotBlank(query.getShareScene())) {
                qw.eq("share_scene", query.getShareScene());
            }
            if (StringUtils.isNotBlank(query.getSpm())) {
                qw.like("spm", query.getSpm());
            }
        }
        qw.orderByDesc("id");
        return qw;
    }
}
