package com.cyl.manager.cms.controller;

import com.cyl.manager.cms.domain.query.VideoDownloadLogQuery;
import com.cyl.manager.cms.service.VideoDownloadLogService;
import com.ruoyi.common.core.controller.BaseController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 视频下载记录 Controller（管理端）
 *
 * @author weile
 */
@RestController
@RequestMapping("/cms/videoDownload")
public class VideoDownloadLogController extends BaseController {

    @Autowired
    private VideoDownloadLogService videoDownloadLogService;

    @PreAuthorize("@ss.hasPermi('cms:videoDownload:list')")
    @PostMapping("/list")
    public ResponseEntity<Map<String, Object>> list(@RequestBody(required = false) VideoDownloadLogQuery query,
                                                    @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(videoDownloadLogService.adminList(query, page, size));
    }
}
