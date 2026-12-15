package com.cyl.manager.cms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.cyl.manager.cms.domain.entity.VideoCase;
import com.cyl.manager.cms.domain.entity.VideoComment;
import com.cyl.manager.cms.domain.query.VideoCommentQuery;
import com.cyl.manager.cms.domain.vo.VideoCommentVO;
import com.cyl.manager.cms.mapper.VideoCaseMapper;
import com.cyl.manager.cms.mapper.VideoCommentMapper;
import com.cyl.manager.ums.domain.entity.Member;
import com.cyl.manager.ums.mapper.MemberMapper;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.exception.base.BaseException;
import com.ruoyi.common.utils.SecurityUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 视频评论 Service。
 *
 * <p>小程序只展示 {@code audit_status=1} 的评论；评论数冗余在
 * {@code cms_video_case.comment_count}，新增/删除/审核状态变化时同步维护。
 *
 * @author weile
 */
@Service
public class VideoCommentService {

    private static final int MAX_CONTENT_LENGTH = 1000;

    @Autowired
    private VideoCommentMapper videoCommentMapper;
    @Autowired
    private VideoCaseMapper videoCaseMapper;
    @Autowired
    private MemberMapper memberMapper;

    // ==================================================================
    // 小程序端
    // ==================================================================

    /**
     * 小程序端：评论列表（只返回已通过审核的，顶级评论按时间倒序，回复跟在下面）。
     *
     * @param videoId 视频id
     * @param page    页码（0 基）
     * @param size    每页条数
     */
    public Map<String, Object> h5List(Long videoId, int page, int size) {
        if (videoId == null) {
            throw new BaseException("视频id不能为空");
        }
        int pageSize = Math.min(Math.max(size, 1), 50);
        int pageNum = Math.max(page, 0);

        // 顶级评论分页
        PageHelper.startPage(pageNum + 1, pageSize);
        LambdaQueryWrapper<VideoComment> topW = new LambdaQueryWrapper<>();
        topW.eq(VideoComment::getVideoId, videoId);
        topW.eq(VideoComment::getAuditStatus, VideoComment.AUDIT_PASS);
        topW.and(w -> w.eq(VideoComment::getParentId, 0L).or().isNull(VideoComment::getParentId));
        topW.orderByDesc(VideoComment::getId);
        List<VideoComment> topList = videoCommentMapper.selectList(topW);
        long total = topList instanceof Page ? ((Page<?>) topList).getTotal() : topList.size();
        List<VideoCommentVO> topVos = toVos(topList);

        // 回复：一次查出这批顶级评论的所有已通过回复
        if (!topVos.isEmpty()) {
            List<Long> topIds = topVos.stream().map(VideoCommentVO::getId).collect(Collectors.toList());
            LambdaQueryWrapper<VideoComment> childW = new LambdaQueryWrapper<>();
            childW.in(VideoComment::getParentId, topIds);
            childW.eq(VideoComment::getAuditStatus, VideoComment.AUDIT_PASS);
            childW.orderByAsc(VideoComment::getId);
            List<VideoCommentVO> childVos = toVos(videoCommentMapper.selectList(childW));
            Map<Long, List<VideoCommentVO>> grouped = childVos.stream()
                    .collect(Collectors.groupingBy(VideoCommentVO::getParentId, LinkedHashMap::new, Collectors.toList()));
            for (VideoCommentVO vo : topVos) {
                List<VideoCommentVO> children = grouped.getOrDefault(vo.getId(), Collections.emptyList());
                String topName = StringUtils.defaultIfBlank(vo.getMemberNickname(), "会员#" + vo.getMemberId());
                for (VideoCommentVO c : children) {
                    c.setParentMemberNickname(topName);
                }
                vo.setChildren(children);
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("content", topVos);
        result.put("totalElements", total);
        result.put("totalPages", pageSize <= 0 ? 1 : (int) Math.ceil((double) total / pageSize));
        result.put("number", pageNum);
        result.put("size", pageSize);
        return result;
    }

    /**
     * 小程序端：发表评论 / 回复（需登录）。
     *
     * <p>先审后发：新评论落库为待审（{@code audit_status=0}），不计入视频评论数，
     * 需管理端「视频评论」审核通过后才会在小程序列表展示。
     *
     * @param videoId  视频id
     * @param content  内容
     * @param parentId 父评论id，可空（顶级传 0 或 null）
     * @param member   当前会员
     */
    @Transactional(rollbackFor = Exception.class)
    public VideoCommentVO h5Add(Long videoId, Long parentId, String content, Member member) {
        if (member == null || member.getId() == null) {
            throw new com.ruoyi.common.exception.ServiceException("请先登录", 401);
        }
        if (videoId == null) {
            throw new BaseException("视频id不能为空");
        }
        VideoCase video = videoCaseMapper.selectById(videoId);
        if (video == null) {
            throw new BaseException("视频不存在或已删除");
        }
        if (video.getPublishStatus() != null && video.getPublishStatus() == 0) {
            throw new BaseException("视频已下架，无法评论");
        }
        String text = content == null ? "" : content.trim();
        if (StringUtils.isBlank(text)) {
            throw new BaseException("评论内容不能为空");
        }
        if (text.length() > MAX_CONTENT_LENGTH) {
            throw new BaseException("评论内容不能超过 " + MAX_CONTENT_LENGTH + " 个字符");
        }
        long pid = parentId == null ? 0L : parentId;
        if (pid > 0) {
            VideoComment parent = videoCommentMapper.selectById(pid);
            if (parent == null || !videoId.equals(parent.getVideoId())) {
                throw new BaseException("回复的评论不存在");
            }
            if (parent.getAuditStatus() == null || parent.getAuditStatus() != VideoComment.AUDIT_PASS) {
                throw new BaseException("回复的评论已删除或未通过审核");
            }
        }
        VideoComment comment = new VideoComment();
        comment.setVideoId(videoId);
        comment.setMemberId(member.getId());
        comment.setContent(text);
        comment.setParentId(pid);
        // 先审后发：新评论默认待审（audit_status=0），管理员在「内容管理 → 视频评论」通过后才在小程序展示
        comment.setAuditStatus(VideoComment.AUDIT_PENDING);
        comment.setCreateBy(member.getId());
        comment.setCreateTime(LocalDateTime.now());
        videoCommentMapper.insert(comment);
        // 待审评论不计入 cms_video_case.comment_count，审核通过时由 audit() 累加

        VideoCommentVO vo = new VideoCommentVO();
        BeanUtils.copyProperties(comment, vo);
        vo.setMemberNickname(member.getNickname());
        vo.setMemberAvatar(member.getAvatar());
        return vo;
    }

    /**
     * 小程序端：删除自己的评论（连同其下回复一起删）。
     */
    @Transactional(rollbackFor = Exception.class)
    public int h5Delete(Long commentId, Member member) {
        if (member == null || member.getId() == null) {
            throw new com.ruoyi.common.exception.ServiceException("请先登录", 401);
        }
        VideoComment db = videoCommentMapper.selectById(commentId);
        if (db == null) {
            throw new BaseException("评论不存在或已删除");
        }
        if (!member.getId().equals(db.getMemberId())) {
            throw new com.ruoyi.common.exception.ServiceException("只能删除自己的评论", 403);
        }
        return deleteWithChildren(db);
    }

    // ==================================================================
    // 管理端
    // ==================================================================

    /**
     * 管理端：评论分页（可按视频/会员/审核状态/关键字筛选）。
     */
    public Map<String, Object> adminList(VideoCommentQuery query, int page, int size) {
        int pageSize = Math.min(Math.max(size, 1), 100);
        int pageNum = Math.max(page, 0);
        PageHelper.startPage(pageNum + 1, pageSize);
        LambdaQueryWrapper<VideoComment> qw = new LambdaQueryWrapper<>();
        if (query != null) {
            if (query.getVideoId() != null) {
                qw.eq(VideoComment::getVideoId, query.getVideoId());
            }
            if (query.getMemberId() != null) {
                qw.eq(VideoComment::getMemberId, query.getMemberId());
            }
            if (query.getAuditStatus() != null) {
                qw.eq(VideoComment::getAuditStatus, query.getAuditStatus());
            }
            if (StringUtils.isNotBlank(query.getKeyword())) {
                qw.like(VideoComment::getContent, query.getKeyword().trim());
            }
        }
        qw.orderByDesc(VideoComment::getId);
        List<VideoComment> list = videoCommentMapper.selectList(qw);
        long total = list instanceof Page ? ((Page<?>) list).getTotal() : list.size();
        List<VideoCommentVO> vos = toVos(list);
        fillVideoTitle(vos);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("content", vos);
        result.put("totalElements", total);
        result.put("totalPages", pageSize <= 0 ? 1 : (int) Math.ceil((double) total / pageSize));
        result.put("number", pageNum);
        result.put("size", pageSize);
        return result;
    }

    /**
     * 管理端：评论详情。
     */
    public VideoCommentVO adminDetail(Long id) {
        VideoComment db = videoCommentMapper.selectById(id);
        if (db == null) {
            throw new BaseException("评论不存在或已删除");
        }
        List<VideoCommentVO> vos = toVos(Collections.singletonList(db));
        fillVideoTitle(vos);
        return vos.get(0);
    }

    /**
     * 管理端：审核评论（1通过 2拒绝 / 0待审），同步维护视频评论计数。
     */
    @Transactional(rollbackFor = Exception.class)
    public int audit(Long id, Integer auditStatus) {
        if (auditStatus == null || (auditStatus != VideoComment.AUDIT_PENDING
                && auditStatus != VideoComment.AUDIT_PASS
                && auditStatus != VideoComment.AUDIT_REJECT)) {
            throw new BaseException("审核状态只能是 0待审 / 1通过 / 2拒绝");
        }
        VideoComment db = videoCommentMapper.selectById(id);
        if (db == null) {
            throw new BaseException("评论不存在或已删除");
        }
        int oldStatus = db.getAuditStatus() == null ? VideoComment.AUDIT_PENDING : db.getAuditStatus();
        if (oldStatus == auditStatus) {
            return 0;
        }
        LambdaUpdateWrapper<VideoComment> uw = new LambdaUpdateWrapper<>();
        uw.eq(VideoComment::getId, id);
        uw.set(VideoComment::getAuditStatus, auditStatus);
        uw.set(VideoComment::getUpdateBy, SecurityUtils.getUserId());
        uw.set(VideoComment::getUpdateTime, LocalDateTime.now());
        int n = videoCommentMapper.update(null, uw);
        int delta = (auditStatus == VideoComment.AUDIT_PASS ? 1 : 0)
                - (oldStatus == VideoComment.AUDIT_PASS ? 1 : 0);
        if (delta != 0) {
            changeCommentCount(db.getVideoId(), delta);
        }
        return n;
    }

    /**
     * 管理端：删除评论（连同其下回复）。
     */
    @Transactional(rollbackFor = Exception.class)
    public int adminDelete(Long id) {
        VideoComment db = videoCommentMapper.selectById(id);
        if (db == null) {
            throw new BaseException("评论不存在或已删除");
        }
        return deleteWithChildren(db);
    }

    // ==================================================================
    // 内部工具
    // ==================================================================

    /**
     * 删除评论及其所有回复，并按删除的已通过数量回退视频评论数。
     */
    private int deleteWithChildren(VideoComment root) {
        List<VideoComment> toDelete = new ArrayList<>();
        toDelete.add(root);
        LambdaQueryWrapper<VideoComment> cw = new LambdaQueryWrapper<>();
        cw.eq(VideoComment::getParentId, root.getId());
        List<VideoComment> children = videoCommentMapper.selectList(cw);
        if (children != null && !children.isEmpty()) {
            toDelete.addAll(children);
        }
        int approvedCount = (int) toDelete.stream()
                .filter(it -> it.getAuditStatus() != null && it.getAuditStatus() == VideoComment.AUDIT_PASS)
                .count();
        List<Long> ids = toDelete.stream().map(VideoComment::getId).collect(Collectors.toList());
        int n = videoCommentMapper.deleteBatchIds(ids);
        if (approvedCount > 0) {
            changeCommentCount(root.getVideoId(), -approvedCount);
        }
        return n;
    }

    private void changeCommentCount(Long videoId, int delta) {
        if (videoId == null) {
            return;
        }
        LambdaUpdateWrapper<VideoCase> uw = new LambdaUpdateWrapper<>();
        uw.eq(VideoCase::getId, videoId);
        uw.setSql("comment_count = GREATEST(IFNULL(comment_count, 0) + (" + delta + "), 0)");
        videoCaseMapper.update(null, uw);
    }

    private List<VideoCommentVO> toVos(List<VideoComment> list) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> memberIds = list.stream().map(VideoComment::getMemberId)
                .filter(it -> it != null).distinct().collect(Collectors.toList());
        Map<Long, Member> memberMap = Collections.emptyMap();
        if (!memberIds.isEmpty()) {
            List<Member> members = memberMapper.selectBatchIds(memberIds);
            memberMap = members.stream().collect(Collectors.toMap(Member::getId, it -> it, (a, b) -> a));
        }
        List<VideoCommentVO> vos = new ArrayList<>();
        for (VideoComment c : list) {
            VideoCommentVO vo = new VideoCommentVO();
            BeanUtils.copyProperties(c, vo);
            Member m = memberMap.get(c.getMemberId());
            if (m != null) {
                vo.setMemberNickname(m.getNickname());
                vo.setMemberAvatar(m.getAvatar());
            }
            vos.add(vo);
        }
        return vos;
    }

    /**
     * 管理端列表补充视频标题与回复目标昵称。
     */
    private void fillVideoTitle(List<VideoCommentVO> vos) {
        if (vos == null || vos.isEmpty()) {
            return;
        }
        List<Long> videoIds = vos.stream().map(VideoCommentVO::getVideoId)
                .filter(it -> it != null).distinct().collect(Collectors.toList());
        if (!videoIds.isEmpty()) {
            List<VideoCase> videos = videoCaseMapper.selectBatchIds(videoIds);
            Map<Long, String> titleMap = videos.stream()
                    .collect(Collectors.toMap(VideoCase::getId, VideoCase::getTitle, (a, b) -> a));
            vos.forEach(v -> {
                if (v.getVideoId() != null) {
                    v.setVideoTitle(titleMap.get(v.getVideoId()));
                }
            });
        }
        List<Long> parentIds = vos.stream().map(VideoCommentVO::getParentId)
                .filter(it -> it != null && it > 0).distinct().collect(Collectors.toList());
        if (!parentIds.isEmpty()) {
            List<VideoComment> parents = videoCommentMapper.selectBatchIds(parentIds);
            if (!parents.isEmpty()) {
                List<Long> parentMemberIds = parents.stream().map(VideoComment::getMemberId)
                        .filter(it -> it != null).distinct().collect(Collectors.toList());
                Map<Long, String> nickMap = Collections.emptyMap();
                if (!parentMemberIds.isEmpty()) {
                    List<Member> members = memberMapper.selectBatchIds(parentMemberIds);
                    nickMap = members.stream().collect(Collectors.toMap(Member::getId,
                            m -> StringUtils.defaultIfBlank(m.getNickname(), "会员#" + m.getId()), (a, b) -> a));
                }
                Map<Long, Long> parentMemberIdMap = parents.stream()
                        .collect(Collectors.toMap(VideoComment::getId, VideoComment::getMemberId, (a, b) -> a));
                Map<Long, String> finalNickMap = nickMap;
                vos.forEach(v -> {
                    Long pmid = v.getParentId();
                    if (pmid != null && pmid > 0) {
                        Long uid = parentMemberIdMap.get(pmid);
                        if (uid != null) {
                            v.setParentMemberNickname(finalNickMap.getOrDefault(uid, "会员#" + uid));
                        }
                    }
                });
            }
        }
    }
}
