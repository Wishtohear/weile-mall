package com.cyl.manager.cms.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.cyl.manager.cms.convert.VideoCaseConvert;
import com.cyl.manager.cms.domain.entity.VideoCase;
import com.cyl.manager.cms.domain.entity.VideoCategory;
import com.cyl.manager.cms.domain.entity.VideoDownloadLog;
import com.cyl.manager.cms.domain.entity.VideoInteraction;
import com.cyl.manager.cms.domain.query.VideoCaseQuery;
import com.cyl.manager.cms.domain.vo.VideoCaseVO;
import com.cyl.manager.cms.mapper.VideoCaseMapper;
import com.cyl.manager.cms.mapper.VideoCategoryMapper;
import com.cyl.manager.cms.mapper.VideoDownloadLogMapper;
import com.cyl.manager.cms.mapper.VideoInteractionMapper;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.exception.base.BaseException;
import com.ruoyi.common.storage.StorageRouter;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.service.ISysConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.cyl.manager.ums.domain.entity.Member;

/**
 * 视频案例Service业务层处理
 *
 * <p>库里存对象存储 key，对外 VO 额外提供完整地址（{@code coverUrlFull}/{@code videoUrlFull}），
 * 由 {@link StorageRouter#getUrl(String)} 生成，兼容历史完整 URL。
 *
 * @author weile
 */
@Service
public class VideoCaseService {

    /** 互动类型：点赞 */
    private static final int TYPE_LIKE = 1;
    /** 互动类型：收藏 */
    private static final int TYPE_COLLECT = 2;
    /** 下载配置 sys_config 键（V25） */
    private static final String CFG_VIDEO_DOWNLOAD = "mall.videoDownload";

    @Autowired
    private VideoCaseMapper videoCaseMapper;
    @Autowired
    private VideoCategoryMapper videoCategoryMapper;
    @Autowired
    private VideoInteractionMapper videoInteractionMapper;
    @Autowired
    private com.cyl.manager.cms.mapper.VideoCommentMapper videoCommentMapper;
    @Autowired
    private VideoDownloadLogMapper videoDownloadLogMapper;
    @Autowired
    private com.cyl.manager.cms.service.VideoDownloadLogService videoDownloadLogService;
    @Autowired
    private ISysConfigService sysConfigService;
    @Autowired
    private VideoCaseConvert convert;
    @Autowired
    private StorageRouter storageRouter;

    // ------------------------------------------------------------------
    // 管理端
    // ------------------------------------------------------------------

    /**
     * 查询视频案例列表（管理端，无上架过滤）。
     */
    public PageImpl<VideoCaseVO> selectPage(VideoCaseQuery query, Pageable page) {
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        List<VideoCase> list = videoCaseMapper.selectList(buildWrapper(query));
        long total = list instanceof Page ? ((Page<?>) list).getTotal() : list.size();
        List<VideoCaseVO> vos = fillFullUrl(convert.dos2vos(list));
        return new PageImpl<>(vos, page, total);
    }

    public VideoCase selectById(Long id) {
        return videoCaseMapper.selectById(id);
    }

    public int insert(VideoCase videoCase) {
        videoCase.setCreateTime(LocalDateTime.now());
        videoCase.setCreateBy(SecurityUtils.getUserId());
        if (videoCase.getPublishStatus() == null) {
            videoCase.setPublishStatus(1);
        }
        return videoCaseMapper.insert(videoCase);
    }

    public int update(VideoCase videoCase) {
        if (videoCase.getId() == null) {
            throw new BaseException("修改视频案例必须指定 id");
        }
        videoCase.setUpdateTime(LocalDateTime.now());
        videoCase.setUpdateBy(SecurityUtils.getUserId());
        return videoCaseMapper.updateById(videoCase);
    }

    /**
     * 删除视频案例，同时清掉该视频的互动记录与评论，避免残留脏数据。
     */
    @Transactional(rollbackFor = Exception.class)
    public int deleteById(Long id) {
        LambdaQueryWrapper<VideoInteraction> qw = new LambdaQueryWrapper<>();
        qw.eq(VideoInteraction::getVideoId, id);
        videoInteractionMapper.delete(qw);
        LambdaQueryWrapper<com.cyl.manager.cms.domain.entity.VideoComment> cw = new LambdaQueryWrapper<>();
        cw.eq(com.cyl.manager.cms.domain.entity.VideoComment::getVideoId, id);
        videoCommentMapper.delete(cw);
        LambdaQueryWrapper<VideoDownloadLog> dw = new LambdaQueryWrapper<>();
        dw.eq(VideoDownloadLog::getVideoId, id);
        videoDownloadLogMapper.delete(dw);
        return videoCaseMapper.deleteById(id);
    }

    // ------------------------------------------------------------------
    // 小程序 / H5
    // ------------------------------------------------------------------

    /**
     * 小程序列表：只返回上架视频，置顶优先、再按排序。
     */
    public List<VideoCaseVO> h5List(VideoCaseQuery query, Pageable page) {
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        query.setPublishStatus(1);
        QueryWrapper<VideoCase> qw = buildWrapper(query);
        qw.orderByDesc("is_top");
        qw.orderByAsc("sort");
        qw.orderByDesc("id");
        List<VideoCaseVO> vos = convert.dos2vos(videoCaseMapper.selectList(qw));
        fillCategoryName(vos);
        return fillFullUrl(vos);
    }

    /**
     * 小程序详情：返回完整地址、系列名，以及当前会员的点赞/收藏状态。
     *
     * @param id             视频id
     * @param currentMemberId 当前登录会员id，未登录传 null
     */
    public VideoCaseVO h5Detail(Long id, Long currentMemberId) {
        VideoCase video = videoCaseMapper.selectById(id);
        if (video == null) {
            throw new BaseException("视频不存在或已删除");
        }
        if (video.getPublishStatus() != null && video.getPublishStatus() == 0) {
            throw new BaseException("视频已下架");
        }
        VideoCaseVO vo = convert.do2vo(video);
        if (video.getCategoryId() != null) {
            VideoCategory category = videoCategoryMapper.selectById(video.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
            }
        }
        if (currentMemberId != null) {
            vo.setLiked(hasInteraction(id, currentMemberId, TYPE_LIKE));
            vo.setCollected(hasInteraction(id, currentMemberId, TYPE_COLLECT));
        } else {
            vo.setLiked(false);
            vo.setCollected(false);
        }
        fillFullUrl(Collections.singletonList(vo));
        return vo;
    }

    /**
     * 会员下载：校验上架状态与会员权限后，签发短时效下载地址。
     *
     * <p>会员判定口径：{@code ums_member.level > 0}（企业/门店会员申请审核通过会自动升级；
     * 管理员也可在会员列表手动调整）。视频 {@code need_vip=1} 时非会员拒绝并返回明确原因。
     *
     * @param id     视频id
     * @param member 当前登录会员
     * @return {@code {url, expire, filename}}
     */
    public Map<String, Object> createDownloadInfo(Long id, Member member) {
        if (member == null || member.getId() == null) {
            throw new com.ruoyi.common.exception.ServiceException("请先登录", 401);
        }
        VideoCase video = videoCaseMapper.selectById(id);
        if (video == null) {
            throw new BaseException("视频不存在或已删除");
        }
        if (video.getPublishStatus() != null && video.getPublishStatus() == 0) {
            throw new BaseException("视频已下架");
        }
        boolean isVip = member.getLevel() != null && member.getLevel() > 0;
        if (video.getNeedVip() != null && video.getNeedVip() == 1 && !isVip) {
            throw new com.ruoyi.common.exception.ServiceException("会员可下载高清视频，请先加入会员", 403);
        }
        String key = StringUtils.isNotBlank(video.getVideoKey()) ? video.getVideoKey() : video.getVideoUrl();
        if (StringUtils.isBlank(key)) {
            throw new BaseException("该视频暂无可下载文件");
        }
        // 单日下载次数限制（sys_config.mall.videoDownload.maxPerDay，0 表示不限制）
        int maxPerDay = loadDownloadMaxPerDay();
        if (maxPerDay > 0) {
            int todayCount = videoDownloadLogService.countTodayByMember(member.getId());
            if (todayCount >= maxPerDay) {
                throw new BaseException("今日下载次数已达上限（" + maxPerDay + " 次），请明天再试");
            }
        }
        long expireSeconds = 300L;
        String url = storageRouter.getSignedUrl(key, expireSeconds);
        // 记录下载（频控与统计用）
        VideoDownloadLog log = new VideoDownloadLog();
        log.setVideoId(id);
        log.setVideoTitle(video.getTitle());
        log.setMemberId(member.getId());
        log.setMemberNickname(member.getNickname());
        log.setCreateTime(LocalDateTime.now());
        videoDownloadLogMapper.insert(log);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("url", url);
        result.put("expire", System.currentTimeMillis() / 1000 + expireSeconds);
        result.put("filename", buildDownloadFilename(video, key));
        if (maxPerDay > 0) {
            result.put("remainingToday", Math.max(0, maxPerDay - videoDownloadLogService.countTodayByMember(member.getId())));
        }
        return result;
    }

    /**
     * 读取下载配置的单日上限（坏 JSON 或缺失时返回 0 = 不限制）。
     */
    private int loadDownloadMaxPerDay() {
        String raw = sysConfigService.selectConfigByKey(CFG_VIDEO_DOWNLOAD);
        if (StringUtils.isBlank(raw)) {
            return 0;
        }
        try {
            JSONObject json = JSON.parseObject(raw);
            if (json == null) {
                return 0;
            }
            Integer v = json.getInteger("maxPerDay");
            return v == null || v < 0 ? 0 : v;
        } catch (Exception ignore) {
            return 0;
        }
    }

    private String buildDownloadFilename(VideoCase video, String key) {
        String base = StringUtils.isNotBlank(video.getTitle()) ? video.getTitle().trim() : "video";
        // 去掉文件名非法字符，避免下载/保存相册失败
        base = base.replaceAll("[\\\\/:*?\"<>|\\r\\n]", "_");
        String ext = StringUtils.substringAfterLast(key, ".");
        if (StringUtils.isBlank(ext) || ext.length() > 5 || ext.contains("/")) {
            ext = "mp4";
        }
        return base + "." + ext;
    }

    /**
     * 播放量 +1。
     */    public void increaseViewCount(Long id) {
        LambdaUpdateWrapper<VideoCase> uw = new LambdaUpdateWrapper<>();
        uw.eq(VideoCase::getId, id);
        uw.setSql("view_count = IFNULL(view_count, 0) + 1");
        videoCaseMapper.update(null, uw);
    }

    /**
     * 点赞/取消点赞、收藏/取消收藏（同一接口切换）。
     *
     * @param id       视频id
     * @param memberId 会员id
     * @param type     1点赞 2收藏
     * @return true=当前处于已操作状态（已赞/已收藏），false=已取消
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleInteraction(Long id, Long memberId, Integer type) {
        if (type == null || (type != TYPE_LIKE && type != TYPE_COLLECT)) {
            throw new BaseException("互动类型错误，仅支持 1点赞 2收藏");
        }
        VideoCase video = videoCaseMapper.selectById(id);
        if (video == null) {
            throw new BaseException("视频不存在或已删除");
        }
        LambdaQueryWrapper<VideoInteraction> qw = new LambdaQueryWrapper<>();
        qw.eq(VideoInteraction::getVideoId, id);
        qw.eq(VideoInteraction::getMemberId, memberId);
        qw.eq(VideoInteraction::getType, type);
        VideoInteraction exists = videoInteractionMapper.selectOne(qw);

        boolean nowOn;
        if (exists != null) {
            videoInteractionMapper.deleteById(exists.getId());
            nowOn = false;
            changeCount(id, type, -1);
        } else {
            VideoInteraction record = new VideoInteraction();
            record.setVideoId(id);
            record.setMemberId(memberId);
            record.setType(type);
            record.setCreateTime(LocalDateTime.now());
            videoInteractionMapper.insert(record);
            nowOn = true;
            changeCount(id, type, 1);
        }
        return nowOn;
    }

    /**
     * 当前会员的收藏列表（我的-收藏，视频部分）。
     */
    public List<VideoCaseVO> h5CollectedList(Long memberId, Pageable page) {
        LambdaQueryWrapper<VideoInteraction> iw = new LambdaQueryWrapper<>();
        iw.eq(VideoInteraction::getMemberId, memberId);
        iw.eq(VideoInteraction::getType, TYPE_COLLECT);
        iw.orderByDesc(VideoInteraction::getId);
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        List<Long> videoIds = videoInteractionMapper.selectList(iw).stream()
                .map(VideoInteraction::getVideoId).collect(Collectors.toList());
        if (videoIds.isEmpty()) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<VideoCase> vw = new LambdaQueryWrapper<>();
        vw.in(VideoCase::getId, videoIds);
        vw.eq(VideoCase::getPublishStatus, 1);
        List<VideoCase> videos = videoCaseMapper.selectList(vw);
        Map<Long, VideoCase> map = videos.stream()
                .collect(Collectors.toMap(VideoCase::getId, it -> it));
        // 保持收藏时间倒序
        List<VideoCaseVO> vos = videoIds.stream()
                .map(map::get).filter(it -> it != null)
                .map(convert::do2vo).collect(Collectors.toList());
        vos.forEach(it -> {
            it.setCollected(true);
            it.setLiked(hasInteraction(it.getId(), memberId, TYPE_LIKE));
        });
        fillCategoryName(vos);
        return fillFullUrl(vos);
    }

    // ------------------------------------------------------------------
    // 内部工具
    // ------------------------------------------------------------------

    private QueryWrapper<VideoCase> buildWrapper(VideoCaseQuery query) {
        QueryWrapper<VideoCase> qw = new QueryWrapper<>();
        if (query == null) {
            return qw;
        }
        if (query.getCategoryId() != null) {
            qw.eq("category_id", query.getCategoryId());
        }
        if (query.getPublishStatus() != null) {
            qw.eq("publish_status", query.getPublishStatus());
        }
        if (query.getIsTop() != null) {
            qw.eq("is_top", query.getIsTop());
        }
        if (StringUtils.isNotEmpty(query.getTag())) {
            qw.eq("tag", query.getTag());
        }
        if (StringUtils.isNotEmpty(query.getTitleLike())) {
            qw.like("title", query.getTitleLike());
        }
        if (StringUtils.isNotEmpty(query.getSearch())) {
            String kw = query.getSearch().trim();
            qw.and(w -> w.like("title", kw).or().like("summary", kw));
        }
        if (StringUtils.isNotEmpty(query.getOrderField())) {
            boolean desc = "desc".equalsIgnoreCase(query.getOrderSort());
            qw.orderBy(true, !desc, query.getOrderField());
        }
        return qw;
    }

    private boolean hasInteraction(Long videoId, Long memberId, int type) {
        LambdaQueryWrapper<VideoInteraction> qw = new LambdaQueryWrapper<>();
        qw.eq(VideoInteraction::getVideoId, videoId);
        qw.eq(VideoInteraction::getMemberId, memberId);
        qw.eq(VideoInteraction::getType, type);
        return videoInteractionMapper.selectCount(qw) > 0;
    }

    private void changeCount(Long videoId, int type, int delta) {
        String column = type == TYPE_LIKE ? "like_count" : "collect_count";
        LambdaUpdateWrapper<VideoCase> uw = new LambdaUpdateWrapper<>();
        uw.eq(VideoCase::getId, videoId);
        // 用 GREATEST 兜底，避免计数出现负数
        uw.setSql(column + " = GREATEST(IFNULL(" + column + ", 0) + (" + delta + "), 0)");
        videoCaseMapper.update(null, uw);
    }

    private void fillCategoryName(List<VideoCaseVO> vos) {
        if (vos.isEmpty()) {
            return;
        }
        List<Long> categoryIds = vos.stream().map(VideoCaseVO::getCategoryId)
                .filter(it -> it != null).distinct().collect(Collectors.toList());
        if (categoryIds.isEmpty()) {
            return;
        }
        List<VideoCategory> categories = videoCategoryMapper.selectBatchIds(categoryIds);
        Map<Long, String> nameMap = categories.stream()
                .collect(Collectors.toMap(VideoCategory::getId, VideoCategory::getName, (a, b) -> a));
        vos.forEach(it -> {
            if (it.getCategoryId() != null) {
                it.setCategoryName(nameMap.get(it.getCategoryId()));
            }
        });
    }

    /**
     * 用对象存储 key 生成可直接访问的完整地址。
     */
    private List<VideoCaseVO> fillFullUrl(List<VideoCaseVO> vos) {
        for (VideoCaseVO vo : vos) {
            vo.setCoverUrlFull(storageRouter.getUrl(vo.getCoverUrl()));
            vo.setVideoUrlFull(storageRouter.getUrl(vo.getVideoUrl()));
        }
        return vos;
    }
}
