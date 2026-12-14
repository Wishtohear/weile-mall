package com.cyl.manager.mkt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.cyl.manager.mkt.domain.entity.ShareLog;
import com.cyl.manager.mkt.domain.form.ShareLogForm;
import com.cyl.manager.mkt.mapper.ShareLogMapper;
import com.cyl.manager.ums.domain.entity.Member;
import com.cyl.manager.ums.mapper.MemberMapper;
import com.github.pagehelper.PageHelper;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 分享记录Service业务层处理（S6 任务 6.3 / 6.7）。
 *
 * <p>两条职责：
 * <ol>
 *   <li><b>分享埋点</b>：访客（当前登录会员）通过分享链接进入时，记录「谁分享了什么」；</li>
 *   <li><b>上下级绑定</b>：访客尚未绑定推广员时，把其 {@code ums_member.spread_uid} 写成分享者 id
 *       （首期只做一级，先到先得，已有上级不覆盖）。</li>
 * </ol>
 *
 * @author weile
 */
@Service
public class ShareLogService {

    private static final Logger log = LoggerFactory.getLogger(ShareLogService.class);
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private ShareLogMapper shareLogMapper;
    @Autowired
    private MemberMapper memberMapper;

    /**
     * 记录分享并绑定上下级关系。
     *
     * @param currentMemberId 当前登录会员（即通过链接进入的访客）
     * @param form            前端上报的 spm 解析结果
     * @return 新增/已存在的分享记录；无法识别分享者时返回 null（不报错，埋点失败不影响浏览）
     */
    @Transactional(rollbackFor = Exception.class)
    public ShareLog recordShare(Long currentMemberId, ShareLogForm form) {
        if (currentMemberId == null || form == null) {
            return null;
        }
        ShareLogForm f = form;
        String spm = StringUtils.trimToEmpty(f.getSpm());
        String[] parts = StringUtils.isBlank(spm) ? new String[0] : spm.split("\\.");

        // 分享者 id：优先取 shareId，其次取 spm 第一段
        String shareIdStr = StringUtils.isNotBlank(f.getShareId())
                ? f.getShareId().trim()
                : (parts.length > 0 ? parts[0].trim() : "");
        Long sharerId = parseLong(shareIdStr);
        if (sharerId == null || sharerId <= 0 || sharerId.equals(currentMemberId)) {
            // spm 无效或自己打开自己的链接：不记录、不绑定
            return null;
        }
        Member sharer = memberMapper.selectById(sharerId);
        if (sharer == null) {
            return null;
        }

        // 已存在完全相同的记录（同一访客重复打开同一分享链接）→ 直接返回，避免刷屏
        if (StringUtils.isNotBlank(spm)) {
            LambdaQueryWrapper<ShareLog> dupQw = new LambdaQueryWrapper<>();
            dupQw.eq(ShareLog::getMemberId, sharerId);
            dupQw.eq(ShareLog::getOpenMemberId, currentMemberId);
            dupQw.eq(ShareLog::getSpm, spm);
            dupQw.last("LIMIT 1");
            ShareLog dup = shareLogMapper.selectOne(dupQw);
            if (dup != null) {
                return dup;
            }
        }

        // 上下级绑定：仅当访客尚未绑定（spread_uid 为空或 0），先到先得
        bindSpreadIfAbsent(currentMemberId, sharerId);

        ShareLog record = new ShareLog();
        record.setMemberId(sharerId);
        record.setOpenMemberId(currentMemberId);
        record.setSpm(StringUtils.isBlank(spm) ? null : spm);
        record.setPageType(resolvePageType(f, parts));
        record.setPageId(resolvePageId(f, parts));
        record.setPlatform(resolvePlatform(f, parts));
        record.setFromType(resolveFrom(f, parts));
        record.setShareScene(StringUtils.isNotBlank(f.getScene()) ? f.getScene() : f.getPage());
        record.setCreateTime(LocalDateTime.now());
        shareLogMapper.insert(record);
        return record;
    }

    /**
     * 绑定推广关系（幂等 + 不覆盖已有上级）。
     * <p>全局 update-strategy: ignored，必须用 UpdateWrapper 只 set 变更列。
     */
    private void bindSpreadIfAbsent(Long memberId, Long sharerId) {
        Member current = memberMapper.selectById(memberId);
        if (current == null) {
            return;
        }
        Long currentSpread = current.getSpreadUid();
        if (currentSpread != null && currentSpread != 0L) {
            return;
        }
        UpdateWrapper<Member> uw = new UpdateWrapper<>();
        uw.eq("id", memberId)
                .and(w -> w.isNull("spread_uid").or().eq("spread_uid", 0))
                .set("spread_uid", sharerId)
                .set("spread_time", LocalDateTime.now());
        int rows = memberMapper.update(null, uw);
        log.info("[share] 绑定推广关系 member={} -> spread_uid={} rows={}", memberId, sharerId, rows);
    }

    /**
     * 我的分享记录（当前会员作为分享者，展示通过链接进入的访客）。
     *
     * @return 列表项结构对齐小程序 share-log.vue：{user:{avatar,nickname}, ext:{memo,image}, create_time}
     */
    public org.springframework.data.domain.PageImpl<Map<String, Object>> myShareLogs(Long memberId, Pageable page) {
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        LambdaQueryWrapper<ShareLog> qw = new LambdaQueryWrapper<>();
        qw.eq(ShareLog::getMemberId, memberId);
        qw.orderByDesc(ShareLog::getId);
        List<ShareLog> rows = shareLogMapper.selectList(qw);
        long total = rows instanceof com.github.pagehelper.Page
                ? ((com.github.pagehelper.Page<?>) rows).getTotal() : rows.size();
        if (rows.isEmpty()) {
            return new org.springframework.data.domain.PageImpl<>(new ArrayList<>(), page, 0);
        }

        Set<Long> openIds = rows.stream().map(ShareLog::getOpenMemberId)
                .filter(it -> it != null && it != 0L).collect(Collectors.toSet());
        Map<Long, Member> openMap = openIds.isEmpty() ? Collections.emptyMap()
                : memberMapper.selectBatchIds(openIds).stream()
                .collect(Collectors.toMap(Member::getId, it -> it, (a, b) -> a));

        List<Map<String, Object>> views = new ArrayList<>();
        for (ShareLog row : rows) {
            Map<String, Object> view = new LinkedHashMap<>();
            view.put("id", row.getId());

            Member visitor = row.getOpenMemberId() == null ? null : openMap.get(row.getOpenMemberId());
            Map<String, Object> user = new LinkedHashMap<>();
            user.put("avatar", visitor == null ? "" : StringUtils.defaultString(visitor.getAvatar()));
            user.put("nickname", visitor == null ? "访客" : StringUtils.defaultString(visitor.getNickname()));
            view.put("user", user);

            Map<String, Object> ext = new LinkedHashMap<>();
            ext.put("memo", buildMemo(row));
            ext.put("image", "");
            view.put("ext", ext);

            view.put("create_time", row.getCreateTime() == null ? null
                    : row.getCreateTime().format(TIME_FMT));
            views.add(view);
        }
        return new org.springframework.data.domain.PageImpl<>(views, page, total);
    }

    private String buildMemo(ShareLog row) {
        String pageType = row.getPageType();
        if ("1".equals(pageType)) {
            return "通过你的分享访问了首页";
        }
        if ("2".equals(pageType)) {
            return "通过你的分享访问了商品详情";
        }
        if ("3".equals(pageType) || "5".equals(pageType)) {
            return "通过你的分享访问了拼团活动";
        }
        if ("4".equals(pageType)) {
            return "通过你的分享访问了秒杀商品";
        }
        return "通过你的分享访问了页面";
    }

    // ------------------------------------------------------------------
    // spm 字段解析
    // ------------------------------------------------------------------

    private String resolvePageType(ShareLogForm f, String[] parts) {
        if (parts.length > 1 && StringUtils.isNotBlank(parts[1])) {
            return parts[1];
        }
        return pageTypeOfPath(f.getPage());
    }

    private String resolvePageId(ShareLogForm f, String[] parts) {
        if (parts.length > 2 && StringUtils.isNotBlank(parts[2])) {
            return parts[2];
        }
        if (f.getQuery() instanceof Map) {
            Object id = ((Map<?, ?>) f.getQuery()).get("id");
            return id == null ? null : String.valueOf(id);
        }
        return f.getQuery() == null ? null : String.valueOf(f.getQuery());
    }

    private String resolvePlatform(ShareLogForm f, String[] parts) {
        if (StringUtils.isNotBlank(f.getPlatform())) {
            return f.getPlatform();
        }
        int idx = parseIdx(parts, 3);
        String[] names = {"H5", "WechatOfficialAccount", "WechatMiniProgram", "App"};
        return idx >= 1 && idx <= names.length ? names[idx - 1] : null;
    }

    private String resolveFrom(ShareLogForm f, String[] parts) {
        if (StringUtils.isNotBlank(f.getFrom())) {
            return f.getFrom();
        }
        int idx = parseIdx(parts, 4);
        String[] names = {"forward", "poster", "link"};
        return idx >= 1 && idx <= names.length ? names[idx - 1] : null;
    }

    private String pageTypeOfPath(String path) {
        if (StringUtils.isBlank(path)) {
            return null;
        }
        if (path.contains("/pages/goods/groupon")) return "3";
        if (path.contains("/pages/goods/seckill")) return "4";
        if (path.contains("/pages/activity/groupon")) return "5";
        if (path.contains("/pages/goods/index")) return "2";
        return "1";
    }

    private int parseIdx(String[] parts, int idx) {
        if (parts.length <= idx) {
            return -1;
        }
        String v = parts[idx] == null ? "" : parts[idx].trim();
        if (v.isEmpty()) {
            return -1;
        }
        try {
            return (int) Math.round(Double.parseDouble(v));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private Long parseLong(String s) {
        if (StringUtils.isBlank(s)) {
            return null;
        }
        try {
            return Long.parseLong(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
