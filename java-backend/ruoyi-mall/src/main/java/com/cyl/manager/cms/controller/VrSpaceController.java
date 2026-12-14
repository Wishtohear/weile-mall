package com.cyl.manager.cms.controller;

import com.cyl.manager.cms.domain.entity.VrSpace;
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
 * VR 户型 Controller（管理端）
 *
 * @author weile
 */
@RestController
@RequestMapping("/cms/vrSpace")
public class VrSpaceController extends BaseController {

    @Autowired
    private VrService vrService;

    @PreAuthorize("@ss.hasPermi('cms:vrSpace:list')")
    @PostMapping("/list")
    public ResponseEntity<List<VrSpace>> list() {
        return ResponseEntity.ok(vrService.adminSpaces());
    }

    @PreAuthorize("@ss.hasPermi('cms:vrSpace:query')")
    @GetMapping(value = "/{id}")
    public ResponseEntity<VrSpace> getInfo(@PathVariable("id") Long id) {
        return ResponseEntity.ok(vrService.selectSpaceById(id));
    }

    @PreAuthorize("@ss.hasPermi('cms:vrSpace:add')")
    @Log(title = "VR户型", businessType = BusinessType.INSERT)
    @PostMapping
    public ResponseEntity<Integer> add(@RequestBody VrSpace space) {
        return ResponseEntity.ok(vrService.insertSpace(space));
    }

    @PreAuthorize("@ss.hasPermi('cms:vrSpace:edit')")
    @Log(title = "VR户型", businessType = BusinessType.UPDATE)
    @PutMapping
    public ResponseEntity<Integer> edit(@RequestBody VrSpace space) {
        return ResponseEntity.ok(vrService.updateSpace(space));
    }

    @PreAuthorize("@ss.hasPermi('cms:vrSpace:remove')")
    @Log(title = "VR户型", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<Integer> remove(@PathVariable Long id) {
        return ResponseEntity.ok(vrService.deleteSpace(id));
    }
}
