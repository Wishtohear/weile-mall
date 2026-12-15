package com.cyl.manager.cms.controller;

import com.cyl.manager.cms.domain.query.VideoCommentQuery;
import com.cyl.manager.cms.domain.vo.VideoCommentVO;
import com.cyl.manager.cms.service.VideoCommentService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 视频评论 Controller（管理端）
 *
 * @author weile
 */
@RestController
@RequestMapping("/cms/videoComment")
public class VideoCommentController extends BaseController {

    @Autowired
    private VideoCommentService videoCommentService;

    @PreAuthorize("@ss.hasPermi('cms:videoComment:list')")
    @PostMapping("/list")
    public ResponseEntity<Map<String, Object>> list(@RequestBody(required = false) VideoCommentQuery query,
                                                    @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(videoCommentService.adminList(query, page, size));
    }

    @PreAuthorize("@ss.hasPermi('cms:videoComment:query')")
    @GetMapping("/{id}")
    public ResponseEntity<VideoCommentVO> getInfo(@PathVariable Long id) {
        return ResponseEntity.ok(videoCommentService.adminDetail(id));
    }

    @PreAuthorize("@ss.hasPermi('cms:videoComment:audit')")
    @Log(title = "视频评论审核", businessType = BusinessType.UPDATE)
    @PostMapping("/audit/{id}")
    public AjaxResult audit(@PathVariable Long id, @RequestParam Integer auditStatus) {
        return AjaxResult.successData(videoCommentService.audit(id, auditStatus));
    }

    @PreAuthorize("@ss.hasPermi('cms:videoComment:remove')")
    @Log(title = "视频评论", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<Integer> remove(@PathVariable Long id) {
        return ResponseEntity.ok(videoCommentService.adminDelete(id));
    }
}
