package com.cyl.manager.cms.controller;

import com.cyl.manager.cms.domain.entity.VideoCase;
import com.cyl.manager.cms.domain.query.VideoCaseQuery;
import com.cyl.manager.cms.domain.vo.VideoCaseVO;
import com.cyl.manager.cms.service.VideoCaseService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 视频案例Controller（管理端）
 *
 * <p>接口风格跟随商城域：分页参数 {@code page}/{@code size}（0 基），
 * 响应 Spring Data {@code content}/{@code totalElements}。
 *
 * @author weile
 */
@RestController
@RequestMapping("/cms/videoCase")
public class VideoCaseController extends BaseController {

    @Autowired
    private VideoCaseService service;

    @PreAuthorize("@ss.hasPermi('cms:videoCase:list')")
    @PostMapping("/list")
    public ResponseEntity<PageImpl<VideoCaseVO>> list(@RequestBody VideoCaseQuery query, Pageable page) {
        return ResponseEntity.ok(service.selectPage(query, page));
    }

    @PreAuthorize("@ss.hasPermi('cms:videoCase:query')")
    @GetMapping(value = "/{id}")
    public ResponseEntity<VideoCase> getInfo(@PathVariable("id") Long id) {
        return ResponseEntity.ok(service.selectById(id));
    }

    @PreAuthorize("@ss.hasPermi('cms:videoCase:add')")
    @Log(title = "视频案例", businessType = BusinessType.INSERT)
    @PostMapping
    public ResponseEntity<Integer> add(@RequestBody VideoCase videoCase) {
        return ResponseEntity.ok(service.insert(videoCase));
    }

    @PreAuthorize("@ss.hasPermi('cms:videoCase:edit')")
    @Log(title = "视频案例", businessType = BusinessType.UPDATE)
    @PutMapping
    public ResponseEntity<Integer> edit(@RequestBody VideoCase videoCase) {
        return ResponseEntity.ok(service.update(videoCase));
    }

    @PreAuthorize("@ss.hasPermi('cms:videoCase:remove')")
    @Log(title = "视频案例", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<Integer> remove(@PathVariable Long id) {
        return ResponseEntity.ok(service.deleteById(id));
    }
}
