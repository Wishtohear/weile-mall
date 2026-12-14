package com.cyl.manager.cms.controller;

import com.cyl.manager.cms.domain.entity.VideoCategory;
import com.cyl.manager.cms.domain.vo.VideoCategoryVO;
import com.cyl.manager.cms.service.VideoCategoryService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 视频系列分类Controller（管理端）
 *
 * @author weile
 */
@RestController
@RequestMapping("/cms/videoCategory")
public class VideoCategoryController extends BaseController {

    @Autowired
    private VideoCategoryService service;

    /**
     * 列表：返回嵌套树（视频系列数量少，不做分页）。
     */
    @PreAuthorize("@ss.hasPermi('cms:videoCategory:list')")
    @PostMapping("/list")
    public ResponseEntity<List<VideoCategoryVO>> list() {
        return ResponseEntity.ok(service.selectTree());
    }

    @PreAuthorize("@ss.hasPermi('cms:videoCategory:query')")
    @GetMapping(value = "/{id}")
    public ResponseEntity<VideoCategory> getInfo(@PathVariable("id") Long id) {
        return ResponseEntity.ok(service.selectById(id));
    }

    @PreAuthorize("@ss.hasPermi('cms:videoCategory:add')")
    @Log(title = "视频系列", businessType = BusinessType.INSERT)
    @PostMapping
    public ResponseEntity<Integer> add(@RequestBody VideoCategory category) {
        return ResponseEntity.ok(service.insert(category));
    }

    @PreAuthorize("@ss.hasPermi('cms:videoCategory:edit')")
    @Log(title = "视频系列", businessType = BusinessType.UPDATE)
    @PutMapping
    public ResponseEntity<Integer> edit(@RequestBody VideoCategory category) {
        return ResponseEntity.ok(service.update(category));
    }

    @PreAuthorize("@ss.hasPermi('cms:videoCategory:remove')")
    @Log(title = "视频系列", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<Integer> remove(@PathVariable Long id) {
        return ResponseEntity.ok(service.deleteById(id));
    }
}
