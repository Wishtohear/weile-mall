package com.cyl.h5.controller;

import com.cyl.h5.config.SecurityUtil;
import com.cyl.manager.cms.domain.entity.VideoCategory;
import com.cyl.manager.cms.domain.query.VideoCaseQuery;
import com.cyl.manager.cms.domain.vo.VideoCaseVO;
import com.cyl.manager.cms.service.VideoCaseService;
import com.cyl.manager.cms.service.VideoCategoryService;
import com.cyl.manager.ums.domain.entity.Member;
import com.ruoyi.common.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 视频案例Controller（小程序 / H5）
 *
 * <p>免登录可浏览列表与详情；点赞、收藏、我的收藏需登录（走 {@code /h5/**}）。
 *
 * @author weile
 */
@RestController
@RequestMapping
public class H5VideoController {

    @Autowired
    private VideoCaseService videoCaseService;
    @Autowired
    private VideoCategoryService videoCategoryService;
    @Autowired
    private com.cyl.manager.cms.service.VideoCommentService videoCommentService;

    /**
     * 视频系列列表（免登录）。
     */
    @GetMapping("/no-auth/video/category/list")
    public ResponseEntity<List<VideoCategory>> categoryList() {
        return ResponseEntity.ok(videoCategoryService.h5List());
    }

    /**
     * 视频列表（免登录，仅上架）。
     */
    @PostMapping("/no-auth/video/list")
    public ResponseEntity<PageImpl<VideoCaseVO>> list(@RequestBody(required = false) VideoCaseQuery query,
                                                      Pageable page) {
        VideoCaseQuery q = query == null ? new VideoCaseQuery() : query;
        List<VideoCaseVO> list = videoCaseService.h5List(q, page);
        long total = list instanceof com.github.pagehelper.Page
                ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size();
        return ResponseEntity.ok(new PageImpl<>(list, page, total));
    }

    /**
     * 视频详情（免登录；已登录时返回点赞/收藏状态）。
     */
    @GetMapping("/no-auth/video/detail/{id}")
    public ResponseEntity<VideoCaseVO> detail(@PathVariable Long id) {
        Long memberId = currentMemberIdOrNull();
        return ResponseEntity.ok(videoCaseService.h5Detail(id, memberId));
    }

    /**
     * 播放量 +1（免登录）。
     */
    @PostMapping("/no-auth/video/view/{id}")
    public ResponseEntity<Integer> view(@PathVariable Long id) {
        videoCaseService.increaseViewCount(id);
        return ResponseEntity.ok(1);
    }

    /**
     * 点赞/收藏切换（需登录）。type：1点赞 2收藏。
     */
    @PostMapping("/h5/video/interaction/{id}")
    public AjaxResult toggle(@PathVariable Long id, @RequestParam Integer type) {
        Member member = requiredMember();
        boolean on = videoCaseService.toggleInteraction(id, member.getId(), type);
        Map<String, Object> data = new HashMap<>();
        data.put("active", on);
        data.put("type", type);
        return AjaxResult.successData(data);
    }

    /**
     * 我的收藏 - 视频（需登录）。
     */
    @PostMapping("/h5/video/collected")
    public ResponseEntity<PageImpl<VideoCaseVO>> collected(Pageable page) {
        Member member = requiredMember();
        List<VideoCaseVO> list = videoCaseService.h5CollectedList(member.getId(), page);
        long total = list instanceof com.github.pagehelper.Page
                ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size();
        return ResponseEntity.ok(new PageImpl<>(list, page, total));
    }

    /**
     * 会员下载（需登录）。
     *
     * <p>视频 {@code need_vip=1} 时校验 {@code ums_member.level > 0}；
     * 通过后返回 5 分钟有效的签名下载地址。
     */
    @GetMapping("/h5/video/download/{id}")
    public AjaxResult download(@PathVariable Long id) {
        Member member = requiredMember();
        return AjaxResult.successData(videoCaseService.createDownloadInfo(id, member));
    }

    /**
     * 视频评论列表（免登录；只返回已通过审核的评论）。
     *
     * <p>分页参数 {@code page}（0 基）+ {@code size}。
     */
    @GetMapping("/no-auth/video/comment/list/{videoId}")
    public ResponseEntity<Map<String, Object>> commentList(@PathVariable Long videoId,
                                                           @RequestParam(required = false) Integer page,
                                                           @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok(videoCommentService.h5List(videoId,
                page == null ? 0 : page, size == null ? 10 : size));
    }

    /**
     * 发表评论 / 回复（需登录）。
     *
     * <p>请求体：{content, parentId?}。
     */
    @PostMapping("/h5/video/comment/{videoId}")
    public AjaxResult addComment(@PathVariable Long videoId, @RequestBody Map<String, Object> body) {
        Member member = requiredMember();
        String content = body.get("content") == null ? null : String.valueOf(body.get("content"));
        Long parentId = null;
        if (body.get("parentId") != null && !"".equals(String.valueOf(body.get("parentId")))) {
            try {
                parentId = Long.valueOf(String.valueOf(body.get("parentId")));
            } catch (NumberFormatException e) {
                return AjaxResult.error("parentId 格式不正确");
            }
        }
        return AjaxResult.successData(videoCommentService.h5Add(videoId, parentId, content, member));
    }

    /**
     * 删除自己的评论（需登录）。
     */
    @DeleteMapping("/h5/video/comment/{commentId}")
    public AjaxResult deleteComment(@PathVariable Long commentId) {
        Member member = requiredMember();
        int n = videoCommentService.h5Delete(commentId, member);
        return AjaxResult.successData(n);
    }

    private Member requiredMember() {
        Member member = SecurityUtil.getLocalMember();
        if (member == null || member.getId() == null) {
            throw new com.ruoyi.common.exception.ServiceException("请先登录", 401);
        }
        return member;
    }

    private Long currentMemberIdOrNull() {
        Member member = SecurityUtil.getLocalMember();
        return member == null ? null : member.getId();
    }
}
