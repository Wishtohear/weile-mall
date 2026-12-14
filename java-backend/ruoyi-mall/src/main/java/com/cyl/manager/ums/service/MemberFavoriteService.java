package com.cyl.manager.ums.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cyl.manager.cms.domain.entity.VideoCase;
import com.cyl.manager.cms.mapper.VideoCaseMapper;
import com.cyl.manager.pms.domain.entity.Product;
import com.cyl.manager.pms.mapper.ProductMapper;
import com.cyl.manager.ums.domain.entity.MemberFavorite;
import com.cyl.manager.ums.domain.vo.MemberFavoriteVO;
import com.cyl.manager.ums.mapper.MemberFavoriteMapper;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.storage.StorageRouter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 会员收藏Service业务层处理
 *
 * <p>统一支持商品 / 视频案例 / 产品介绍三类收藏，用 {@code bizType} 区分。
 *
 * @author weile
 */
@Service
public class MemberFavoriteService {

    @Autowired
    private MemberFavoriteMapper memberFavoriteMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private VideoCaseMapper videoCaseMapper;
    @Autowired
    private StorageRouter storageRouter;

    /**
     * 切换收藏状态。
     *
     * @param memberId 会员id
     * @param bizType  1商品 2视频案例 3产品介绍
     * @param bizId    业务id
     * @return true=当前已收藏，false=已取消
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean toggle(Long memberId, Integer bizType, Long bizId) {
        MemberFavorite exists = findOne(memberId, bizType, bizId);
        if (exists != null) {
            memberFavoriteMapper.deleteById(exists.getId());
            return false;
        }
        MemberFavorite record = new MemberFavorite();
        record.setMemberId(memberId);
        record.setBizType(bizType);
        record.setBizId(bizId);
        record.setCreateTime(LocalDateTime.now());
        memberFavoriteMapper.insert(record);
        return true;
    }

    /**
     * 判断是否已收藏。
     */
    public boolean isFavorite(Long memberId, Integer bizType, Long bizId) {
        return findOne(memberId, bizType, bizId) != null;
    }

    /**
     * 查询某会员某类收藏的业务id列表（按收藏时间倒序）。
     */
    public List<Long> listBizIds(Long memberId, Integer bizType) {
        LambdaQueryWrapper<MemberFavorite> qw = new LambdaQueryWrapper<>();
        qw.eq(MemberFavorite::getMemberId, memberId);
        if (bizType != null) {
            qw.eq(MemberFavorite::getBizType, bizType);
        }
        qw.orderByDesc(MemberFavorite::getId);
        return memberFavoriteMapper.selectList(qw).stream()
                .map(MemberFavorite::getBizId).collect(Collectors.toList());
    }

    /**
     * 收藏分页列表（补全关联业务的标题/主图/价格）。
     *
     * @param memberId 会员id
     * @param bizType  业务类型，null 表示全部
     * @param page     分页
     */
    public List<MemberFavoriteVO> selectPage(Long memberId, Integer bizType, Pageable page) {
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        LambdaQueryWrapper<MemberFavorite> qw = new LambdaQueryWrapper<>();
        qw.eq(MemberFavorite::getMemberId, memberId);
        if (bizType != null) {
            qw.eq(MemberFavorite::getBizType, bizType);
        }
        qw.orderByDesc(MemberFavorite::getId);
        List<MemberFavorite> rows = memberFavoriteMapper.selectList(qw);
        if (rows.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> productIds = rows.stream()
                .filter(it -> it.getBizType() != null && it.getBizType() != MemberFavorite.BIZ_VIDEO)
                .map(MemberFavorite::getBizId).distinct().collect(Collectors.toList());
        List<Long> videoIds = rows.stream()
                .filter(it -> it.getBizType() != null && it.getBizType() == MemberFavorite.BIZ_VIDEO)
                .map(MemberFavorite::getBizId).distinct().collect(Collectors.toList());

        Map<Long, Product> productMap = productIds.isEmpty() ? Collections.emptyMap()
                : productMapper.selectBatchIds(productIds).stream()
                .collect(Collectors.toMap(Product::getId, it -> it, (a, b) -> a));
        Map<Long, VideoCase> videoMap = videoIds.isEmpty() ? Collections.emptyMap()
                : videoCaseMapper.selectBatchIds(videoIds).stream()
                .collect(Collectors.toMap(VideoCase::getId, it -> it, (a, b) -> a));

        List<MemberFavoriteVO> result = new ArrayList<>();
        for (MemberFavorite row : rows) {
            MemberFavoriteVO vo = new MemberFavoriteVO();
            vo.setId(row.getId());
            vo.setBizType(row.getBizType());
            vo.setBizId(row.getBizId());
            vo.setCreateTime(row.getCreateTime());
            if (row.getBizType() != null && row.getBizType() == MemberFavorite.BIZ_VIDEO) {
                VideoCase video = videoMap.get(row.getBizId());
                if (video != null) {
                    vo.setTitle(video.getTitle());
                    vo.setPic(storageRouter.getUrl(video.getCoverUrl()));
                }
            } else {
                Product product = productMap.get(row.getBizId());
                if (product != null) {
                    vo.setTitle(product.getName());
                    vo.setPic(product.getPic());
                    vo.setPrice(product.getPrice());
                }
            }
            result.add(vo);
        }
        return result;
    }

    /**
     * 取消收藏（幂等：不存在也返回成功）。
     */
    public int remove(Long memberId, Integer bizType, Long bizId) {
        MemberFavorite exists = findOne(memberId, bizType, bizId);
        return exists == null ? 0 : memberFavoriteMapper.deleteById(exists.getId());
    }

    private MemberFavorite findOne(Long memberId, Integer bizType, Long bizId) {
        LambdaQueryWrapper<MemberFavorite> qw = new LambdaQueryWrapper<>();
        qw.eq(MemberFavorite::getMemberId, memberId);
        qw.eq(MemberFavorite::getBizType, bizType);
        qw.eq(MemberFavorite::getBizId, bizId);
        return memberFavoriteMapper.selectOne(qw);
    }
}
