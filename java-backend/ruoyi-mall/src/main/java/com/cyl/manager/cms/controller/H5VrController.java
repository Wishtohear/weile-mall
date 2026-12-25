package com.cyl.manager.cms.controller;

import com.cyl.manager.cms.domain.query.VrSceneQuery;
import com.cyl.manager.cms.domain.vo.VrFilterVO;
import com.cyl.manager.cms.domain.vo.VrMaterialVO;
import com.cyl.manager.cms.domain.vo.VrSceneVO;
import com.cyl.manager.cms.domain.vo.VrSpaceVO;
import com.cyl.manager.cms.service.VrService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * VR 演示厅 Controller（小程序 / H5，免登录）
 *
 * <p>接口契约见 docs/08 §3：
 *   - GET  /no-auth/vr/filter?mode=1
 *   - GET  /no-auth/vr/material/list?groupId=
 *   - GET  /no-auth/vr/space/list
 *   - POST /no-auth/vr/scene/page
 *
 * @author weile
 */
@RestController
@RequestMapping("/no-auth/vr")
public class H5VrController {

    @Autowired
    private VrService vrService;

    @GetMapping("/filter")
    public ResponseEntity<List<VrFilterVO>> filter(@RequestParam(required = false) Integer mode) {
        return ResponseEntity.ok(vrService.h5Filters(mode));
    }

    @GetMapping("/material/list")
    public ResponseEntity<List<VrMaterialVO>> materialList(@RequestParam(required = false) Long groupId) {
        return ResponseEntity.ok(vrService.h5Materials(groupId));
    }

    @GetMapping("/space/list")
    public ResponseEntity<List<VrSpaceVO>> spaceList() {
        return ResponseEntity.ok(vrService.h5Spaces());
    }

    @PostMapping("/scene/page")
    public ResponseEntity<PageImpl<VrSceneVO>> scenePage(@RequestBody(required = false) VrSceneQuery query,
                                                         Pageable page) {
        return ResponseEntity.ok(vrService.h5Scenes(query, page));
    }

    /**
     * 单个场景详情（小程序独立场景页，参考截图 S07）。
     */
    @GetMapping("/scene/{id}")
    public ResponseEntity<VrSceneVO> scene(@PathVariable Long id) {
        return ResponseEntity.ok(vrService.h5Scene(id));
    }
}
