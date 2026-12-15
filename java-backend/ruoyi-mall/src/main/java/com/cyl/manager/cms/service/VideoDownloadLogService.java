package com.cyl.manager.cms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cyl.manager.cms.domain.entity.VideoDownloadLog;
import com.cyl.manager.cms.domain.query.VideoDownloadLogQuery;
import com.cyl.manager.cms.mapper.VideoDownloadLogMapper;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 视频下载记录 Service（管理端）。
 *
 * @author weile
 */
@Service
public class VideoDownloadLogService {

    @Autowired
    private VideoDownloadLogMapper videoDownloadLogMapper;

    /**
     * 管理端：下载记录分页（可按视频/会员/标题关键字筛选）。
     */
    public Map<String, Object> adminList(VideoDownloadLogQuery query, int page, int size) {
        int pageSize = Math.min(Math.max(size, 1), 100);
        int pageNum = Math.max(page, 0);
        PageHelper.startPage(pageNum + 1, pageSize);
        LambdaQueryWrapper<VideoDownloadLog> qw = new LambdaQueryWrapper<>();
        if (query != null) {
            if (query.getVideoId() != null) {
                qw.eq(VideoDownloadLog::getVideoId, query.getVideoId());
            }
            if (query.getMemberId() != null) {
                qw.eq(VideoDownloadLog::getMemberId, query.getMemberId());
            }
            if (StringUtils.isNotBlank(query.getKeyword())) {
                qw.like(VideoDownloadLog::getVideoTitle, query.getKeyword().trim());
            }
        }
        qw.orderByDesc(VideoDownloadLog::getId);
        List<VideoDownloadLog> list = videoDownloadLogMapper.selectList(qw);
        long total = list instanceof Page ? ((Page<?>) list).getTotal() : list.size();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("content", list);
        result.put("totalElements", total);
        result.put("totalPages", pageSize <= 0 ? 1 : (int) Math.ceil((double) total / pageSize));
        result.put("number", pageNum);
        result.put("size", pageSize);
        return result;
    }

    /**
     * 统计某会员从当天 0 点起的下载次数。
     */
    public int countTodayByMember(Long memberId) {
        LocalDateTime todayStart = LocalDateTime.now().toLocalDate().atStartOfDay();
        LambdaQueryWrapper<VideoDownloadLog> qw = new LambdaQueryWrapper<>();
        qw.eq(VideoDownloadLog::getMemberId, memberId);
        qw.ge(VideoDownloadLog::getCreateTime, todayStart);
        return videoDownloadLogMapper.selectCount(qw).intValue();
    }
}
