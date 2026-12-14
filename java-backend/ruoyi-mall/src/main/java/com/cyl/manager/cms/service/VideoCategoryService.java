package com.cyl.manager.cms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cyl.manager.cms.domain.entity.VideoCase;
import com.cyl.manager.cms.domain.entity.VideoCategory;
import com.cyl.manager.cms.domain.vo.VideoCategoryVO;
import com.cyl.manager.cms.mapper.VideoCaseMapper;
import com.cyl.manager.cms.mapper.VideoCategoryMapper;
import com.ruoyi.common.exception.base.BaseException;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 视频系列分类Service业务层处理
 *
 * @author weile
 */
@Service
public class VideoCategoryService {

    @Autowired
    private VideoCategoryMapper videoCategoryMapper;
    @Autowired
    private VideoCaseMapper videoCaseMapper;

    public VideoCategory selectById(Long id) {
        return videoCategoryMapper.selectById(id);
    }

    /**
     * 全部分类，按 parent_id 组装为嵌套树（管理端用）。
     */
    public List<VideoCategoryVO> selectTree() {
        LambdaQueryWrapper<VideoCategory> qw = new LambdaQueryWrapper<>();
        qw.orderByAsc(VideoCategory::getSort, VideoCategory::getId);
        return buildTree(videoCategoryMapper.selectList(qw));
    }

    /**
     * 仅显示中的分类（小程序用，扁平列表）。
     */
    public List<VideoCategory> h5List() {
        LambdaQueryWrapper<VideoCategory> qw = new LambdaQueryWrapper<>();
        qw.eq(VideoCategory::getShowStatus, 1);
        qw.orderByAsc(VideoCategory::getSort, VideoCategory::getId);
        return videoCategoryMapper.selectList(qw);
    }

    public int insert(VideoCategory category) {
        category.setCreateTime(LocalDateTime.now());
        category.setCreateBy(SecurityUtils.getUserId());
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getShowStatus() == null) {
            category.setShowStatus(1);
        }
        return videoCategoryMapper.insert(category);
    }

    public int update(VideoCategory category) {
        if (category.getId() == null) {
            throw new BaseException("修改视频系列必须指定 id");
        }
        category.setUpdateTime(LocalDateTime.now());
        category.setUpdateBy(SecurityUtils.getUserId());
        return videoCategoryMapper.updateById(category);
    }

    /**
     * 删除分类前校验：存在子分类或在用视频时拒绝，避免产生孤儿数据。
     */
    public int deleteById(Long id) {
        LambdaQueryWrapper<VideoCategory> childQw = new LambdaQueryWrapper<>();
        childQw.eq(VideoCategory::getParentId, id);
        if (videoCategoryMapper.selectCount(childQw) > 0) {
            throw new BaseException("该系列下还有子系列，请先删除子系列");
        }
        LambdaQueryWrapper<VideoCase> caseQw = new LambdaQueryWrapper<>();
        caseQw.eq(VideoCase::getCategoryId, id);
        if (videoCaseMapper.selectCount(caseQw) > 0) {
            throw new BaseException("该系列下还有视频案例，请先移除或转移视频");
        }
        return videoCategoryMapper.deleteById(id);
    }

    private List<VideoCategoryVO> buildTree(List<VideoCategory> all) {
        Map<Long, List<VideoCategory>> byParent = all.stream()
                .collect(Collectors.groupingBy(it -> it.getParentId() == null ? 0L : it.getParentId()));

        List<VideoCategoryVO> roots = new ArrayList<>();
        List<Long> usedIds = new ArrayList<>();
        for (VideoCategory it : byParent.getOrDefault(0L, new ArrayList<>())) {
            roots.add(toVO(it, byParent, usedIds));
        }
        // 兜底：父节点不存在的孤儿也提升为根，避免"数据存在但列表看不到"
        for (VideoCategory it : all) {
            if (!usedIds.contains(it.getId())) {
                roots.add(toVO(it, byParent, usedIds));
            }
        }
        return roots;
    }

    private VideoCategoryVO toVO(VideoCategory source, Map<Long, List<VideoCategory>> byParent,
                                 List<Long> usedIds) {
        usedIds.add(source.getId());
        VideoCategoryVO vo = new VideoCategoryVO();
        vo.setId(source.getId());
        vo.setParentId(source.getParentId());
        vo.setName(source.getName());
        vo.setCover(source.getCover());
        vo.setSort(source.getSort());
        vo.setShowStatus(source.getShowStatus());
        vo.setCreateBy(source.getCreateBy());
        vo.setCreateTime(source.getCreateTime());
        vo.setUpdateBy(source.getUpdateBy());
        vo.setUpdateTime(source.getUpdateTime());
        List<VideoCategory> children = byParent.get(source.getId());
        if (children != null && !children.isEmpty()) {
            List<VideoCategoryVO> childVos = new ArrayList<>();
            for (VideoCategory child : children) {
                childVos.add(toVO(child, byParent, usedIds));
            }
            vo.setChildren(childVos);
        }
        return vo;
    }
}
