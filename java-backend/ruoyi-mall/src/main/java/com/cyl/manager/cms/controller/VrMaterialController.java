package com.cyl.manager.cms.controller;

import com.cyl.manager.cms.domain.entity.VrMaterial;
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
 * VR 材质 Controller（管理端）
 *
 * @author weile
 */
@RestController
@RequestMapping("/cms/vrMaterial")
public class VrMaterialController extends BaseController {

    @Autowired
    private VrService vrService;

    @PreAuthorize("@ss.hasPermi('cms:vrMaterial:list')")
    @PostMapping("/list")
    public ResponseEntity<List<VrMaterial>> list(@RequestBody(required = false) VrMaterial query) {
        Long groupId = query == null ? null : query.getGroupId();
        return ResponseEntity.ok(vrService.adminMaterials(groupId));
    }

    @PreAuthorize("@ss.hasPermi('cms:vrMaterial:query')")
    @GetMapping(value = "/{id}")
    public ResponseEntity<VrMaterial> getInfo(@PathVariable("id") Long id) {
        return ResponseEntity.ok(vrService.selectMaterialById(id));
    }

    @PreAuthorize("@ss.hasPermi('cms:vrMaterial:add')")
    @Log(title = "VR材质", businessType = BusinessType.INSERT)
    @PostMapping
    public ResponseEntity<Integer> add(@RequestBody VrMaterial material) {
        return ResponseEntity.ok(vrService.insertMaterial(material));
    }

    @PreAuthorize("@ss.hasPermi('cms:vrMaterial:edit')")
    @Log(title = "VR材质", businessType = BusinessType.UPDATE)
    @PutMapping
    public ResponseEntity<Integer> edit(@RequestBody VrMaterial material) {
        return ResponseEntity.ok(vrService.updateMaterial(material));
    }

    @PreAuthorize("@ss.hasPermi('cms:vrMaterial:remove')")
    @Log(title = "VR材质", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<Integer> remove(@PathVariable Long id) {
        return ResponseEntity.ok(vrService.deleteMaterial(id));
    }
}
