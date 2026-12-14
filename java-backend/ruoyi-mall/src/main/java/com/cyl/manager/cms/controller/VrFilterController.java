package com.cyl.manager.cms.controller;

import com.cyl.manager.cms.domain.entity.VrFilter;
import com.cyl.manager.cms.service.VrService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * VR 筛选维度 Controller（管理端）
 *
 * @author weile
 */
@RestController
@RequestMapping("/cms/vrFilter")
public class VrFilterController extends BaseController {

    @Autowired
    private VrService vrService;

    @PreAuthorize("@ss.hasPermi('cms:vrFilter:list')")
    @PostMapping("/list")
    public ResponseEntity<List<VrFilter>> list(@RequestBody(required = false) VrFilter query) {
        Integer mode = query == null ? null : query.getMode();
        return ResponseEntity.ok(vrService.adminFilters(mode));
    }

    @PreAuthorize("@ss.hasPermi('cms:vrFilter:query')")
    @GetMapping(value = "/{id}")
    public ResponseEntity<VrFilter> getInfo(@PathVariable("id") Long id) {
        return ResponseEntity.ok(vrService.selectFilterById(id));
    }

    @PreAuthorize("@ss.hasPermi('cms:vrFilter:add')")
    @Log(title = "VR筛选维度", businessType = BusinessType.INSERT)
    @PostMapping
    public ResponseEntity<Integer> add(@RequestBody VrFilter filter) {
        return ResponseEntity.ok(vrService.insertFilter(filter));
    }

    @PreAuthorize("@ss.hasPermi('cms:vrFilter:edit')")
    @Log(title = "VR筛选维度", businessType = BusinessType.UPDATE)
    @PutMapping
    public ResponseEntity<Integer> edit(@RequestBody VrFilter filter) {
        return ResponseEntity.ok(vrService.updateFilter(filter));
    }

    @PreAuthorize("@ss.hasPermi('cms:vrFilter:remove')")
    @Log(title = "VR筛选维度", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<Integer> remove(@PathVariable Long id) {
        return ResponseEntity.ok(vrService.deleteFilter(id));
    }
}
