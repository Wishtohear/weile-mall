package com.cyl.manager.cms.controller;

import com.cyl.manager.cms.domain.entity.VrScene;
import com.cyl.manager.cms.domain.query.VrSceneQuery;
import com.cyl.manager.cms.domain.vo.VrSceneVO;
import com.cyl.manager.cms.service.VrService;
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
 * VR 场景 Controller（管理端）
 *
 * @author weile
 */
@RestController
@RequestMapping("/cms/vrScene")
public class VrSceneController extends BaseController {

    @Autowired
    private VrService vrService;

    @PreAuthorize("@ss.hasPermi('cms:vrScene:list')")
    @PostMapping("/list")
    public ResponseEntity<PageImpl<VrSceneVO>> list(@RequestBody(required = false) VrSceneQuery query,
                                                   Pageable page) {
        return ResponseEntity.ok(vrService.adminScenePage(query == null ? new VrSceneQuery() : query, page));
    }

    @PreAuthorize("@ss.hasPermi('cms:vrScene:query')")
    @GetMapping(value = "/{id}")
    public ResponseEntity<VrScene> getInfo(@PathVariable("id") Long id) {
        return ResponseEntity.ok(vrService.selectSceneById(id));
    }

    @PreAuthorize("@ss.hasPermi('cms:vrScene:add')")
    @Log(title = "VR场景", businessType = BusinessType.INSERT)
    @PostMapping
    public ResponseEntity<Integer> add(@RequestBody VrScene scene) {
        return ResponseEntity.ok(vrService.insertScene(scene));
    }

    @PreAuthorize("@ss.hasPermi('cms:vrScene:edit')")
    @Log(title = "VR场景", businessType = BusinessType.UPDATE)
    @PutMapping
    public ResponseEntity<Integer> edit(@RequestBody VrScene scene) {
        return ResponseEntity.ok(vrService.updateScene(scene));
    }

    @PreAuthorize("@ss.hasPermi('cms:vrScene:remove')")
    @Log(title = "VR场景", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<Integer> remove(@PathVariable Long id) {
        return ResponseEntity.ok(vrService.deleteScene(id));
    }
}
