package com.cyl.manager.cms.service;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cyl.manager.cms.domain.entity.VrFilter;
import com.cyl.manager.cms.domain.entity.VrMaterial;
import com.cyl.manager.cms.domain.entity.VrScene;
import com.cyl.manager.cms.domain.entity.VrSpace;
import com.cyl.manager.cms.domain.query.VrSceneQuery;
import com.cyl.manager.cms.domain.vo.VrFilterVO;
import com.cyl.manager.cms.domain.vo.VrMaterialVO;
import com.cyl.manager.cms.domain.vo.VrSceneVO;
import com.cyl.manager.cms.domain.vo.VrSpaceVO;
import com.cyl.manager.cms.mapper.VrFilterMapper;
import com.cyl.manager.cms.mapper.VrMaterialMapper;
import com.cyl.manager.cms.mapper.VrSceneMapper;
import com.cyl.manager.cms.mapper.VrSpaceMapper;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.exception.base.BaseException;
import com.ruoyi.common.storage.StorageRouter;
import com.ruoyi.common.utils.SecurityUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * VR 演示厅 Service（S2 任务 2.6）
 *
 * <p>首期按 D1 决策落图片切换方案（预渲染合成图），不引入 3D 引擎。
 * 场景图片/材质纹理存对象存储 key，对外 VO 补完整地址（兼容历史完整 URL）。
 *
 * @author weile
 */
@Service
public class VrService {

    @Autowired
    private VrSceneMapper sceneMapper;
    @Autowired
    private VrMaterialMapper materialMapper;
    @Autowired
    private VrSpaceMapper spaceMapper;
    @Autowired
    private VrFilterMapper filterMapper;
    @Autowired
    private StorageRouter storageRouter;

    // ==================================================================
    // 小程序端
    // ==================================================================

    /**
     * 筛选维度（底部一级维度 + 二级取值）。
     */
    public List<VrFilterVO> h5Filters(Integer mode) {
        QueryWrapper<VrFilter> qw = new QueryWrapper<>();
        if (mode != null) {
            qw.eq("mode", mode);
        }
        qw.eq("show_status", 1);
        qw.orderByAsc("sort", "id");
        List<VrFilter> list = filterMapper.selectList(qw);
        List<VrFilterVO> result = new ArrayList<>();
        for (VrFilter f : list) {
            VrFilterVO vo = new VrFilterVO();
            vo.setCode(f.getCode());
            vo.setName(f.getName());
            List<VrFilterVO.VrFilterOption> options = new ArrayList<>();
            if (StringUtils.isNotBlank(f.getOptions())) {
                try {
                    List<VrFilterVO.VrFilterOption> parsed =
                            JSON.parseArray(f.getOptions(), VrFilterVO.VrFilterOption.class);
                    if (parsed != null) {
                        options = parsed;
                    }
                } catch (Exception ignored) {
                    // 配置非法时降级为空列表，不影响页面
                }
            }
            vo.setOptions(options);
            result.add(vo);
        }
        return result;
    }

    /**
     * 材质（色卡）列表。
     */
    public List<VrMaterialVO> h5Materials(Long groupId) {
        QueryWrapper<VrMaterial> qw = new QueryWrapper<>();
        if (groupId != null) {
            qw.eq("group_id", groupId);
        }
        qw.eq("show_status", 1);
        qw.orderByAsc("sort", "id");
        List<VrMaterial> list = materialMapper.selectList(qw);
        List<VrMaterialVO> result = new ArrayList<>();
        for (VrMaterial m : list) {
            VrMaterialVO vo = new VrMaterialVO();
            vo.setId(m.getId());
            vo.setGroupId(m.getGroupId());
            vo.setGroupName(m.getGroupName());
            vo.setName(m.getName());
            vo.setCode(m.getCode());
            vo.setThumb(m.getThumb());
            vo.setTextureUrl(m.getTextureUrl());
            vo.setSort(m.getSort());
            vo.setShowStatus(m.getShowStatus());
            vo.setThumbFull(storageRouter.getUrl(m.getThumb()));
            vo.setTextureFull(storageRouter.getUrl(m.getTextureUrl()));
            result.add(vo);
        }
        return result;
    }

    /**
     * 户型（空间）列表。
     */
    public List<VrSpaceVO> h5Spaces() {
        QueryWrapper<VrSpace> qw = new QueryWrapper<>();
        qw.eq("show_status", 1);
        qw.orderByAsc("sort", "id");
        List<VrSpace> list = spaceMapper.selectList(qw);
        List<VrSpaceVO> result = new ArrayList<>();
        for (VrSpace s : list) {
            VrSpaceVO vo = new VrSpaceVO();
            vo.setId(s.getId());
            vo.setName(s.getName());
            vo.setThumb(s.getThumb());
            vo.setArea(s.getArea());
            vo.setAreaRange(s.getAreaRange());
            vo.setSort(s.getSort());
            vo.setShowStatus(s.getShowStatus());
            vo.setThumbFull(storageRouter.getUrl(s.getThumb()));
            result.add(vo);
        }
        return result;
    }

    /**
     * 场景分页（小程序，仅上架）。
     */
    public PageImpl<VrSceneVO> h5Scenes(VrSceneQuery query, Pageable page) {
        VrSceneQuery q = query == null ? new VrSceneQuery() : query;
        q.setPublishStatus(1);
        return selectScenePage(q, page);
    }

    /**
     * 单个场景详情（小程序独立场景页，参考截图 S07「带标题栏的场景加载页」）。
     *
     * <p>只返回已上架场景；不存在或未上架返回 null（前端走空态）。
     */
    public VrSceneVO h5Scene(Long id) {
        if (id == null) {
            return null;
        }
        VrScene scene = sceneMapper.selectById(id);
        if (scene == null || !Integer.valueOf(1).equals(scene.getPublishStatus())) {
            return null;
        }
        List<VrSceneVO> vos = toVos(Collections.singletonList(scene));
        return vos.isEmpty() ? null : vos.get(0);
    }

    // ==================================================================
    // 管理端
    // ==================================================================

    public PageImpl<VrSceneVO> adminScenePage(VrSceneQuery query, Pageable page) {
        return selectScenePage(query, page);
    }

    private PageImpl<VrSceneVO> selectScenePage(VrSceneQuery q, Pageable page) {
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        QueryWrapper<VrScene> qw = new QueryWrapper<>();
        if (q.getMode() != null) {
            qw.eq("mode", q.getMode());
        }
        if (q.getMaterialId() != null) {
            qw.eq("material_id", q.getMaterialId());
        }
        if (q.getSpaceId() != null) {
            qw.eq("space_id", q.getSpaceId());
        }
        if (q.getPublishStatus() != null) {
            qw.eq("publish_status", q.getPublishStatus());
        }
        if (StringUtils.isNotBlank(q.getTitleLike())) {
            qw.like("title", q.getTitleLike().trim());
        }
        if (StringUtils.isNotBlank(q.getStyle())) {
            qw.like("style_tags", q.getStyle().trim());
        }
        if (StringUtils.isNotBlank(q.getAreaRange())) {
            qw.like("area_tags", q.getAreaRange().trim());
        }
        if (StringUtils.isNotBlank(q.getColor())) {
            qw.like("color_tags", q.getColor().trim());
        }
        if (StringUtils.isNotBlank(q.getDoor())) {
            qw.like("door_tags", q.getDoor().trim());
        }
        if (StringUtils.isNotBlank(q.getSoft())) {
            qw.like("soft_tags", q.getSoft().trim());
        }
        if (StringUtils.isNotBlank(q.getPosition())) {
            qw.like("position_tags", q.getPosition().trim());
        }
        if (StringUtils.isNotBlank(q.getOrderField())) {
            boolean desc = "desc".equalsIgnoreCase(q.getOrderSort());
            qw.orderBy(true, !desc, q.getOrderField());
        }
        qw.orderByAsc("id");
        List<VrScene> list = sceneMapper.selectList(qw);
        long total = list instanceof Page ? ((Page<?>) list).getTotal() : list.size();
        return new PageImpl<>(toVos(list), page, total);
    }

    private List<VrSceneVO> toVos(List<VrScene> list) {
        if (list == null || list.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> materialIds = list.stream().map(VrScene::getMaterialId)
                .filter(it -> it != null).distinct().collect(Collectors.toList());
        List<Long> spaceIds = list.stream().map(VrScene::getSpaceId)
                .filter(it -> it != null).distinct().collect(Collectors.toList());
        Map<Long, VrMaterial> materialMap = materialIds.isEmpty() ? Collections.emptyMap()
                : materialMapper.selectBatchIds(materialIds).stream()
                .collect(Collectors.toMap(VrMaterial::getId, it -> it, (a, b) -> a));
        Map<Long, VrSpace> spaceMap = spaceIds.isEmpty() ? Collections.emptyMap()
                : spaceMapper.selectBatchIds(spaceIds).stream()
                .collect(Collectors.toMap(VrSpace::getId, it -> it, (a, b) -> a));
        List<VrSceneVO> result = new ArrayList<>();
        for (VrScene s : list) {
            VrSceneVO vo = new VrSceneVO();
            vo.setId(s.getId());
            vo.setMode(s.getMode());
            vo.setTitle(s.getTitle());
            vo.setCover(s.getCover());
            vo.setMaterialId(s.getMaterialId());
            vo.setSpaceId(s.getSpaceId());
            vo.setImageUrl(s.getImageUrl());
            vo.setPanoUrl(s.getPanoUrl());
            vo.setKujialeUrl(s.getKujialeUrl());
            vo.setImageKey(s.getImageKey());
            vo.setStyleTags(s.getStyleTags());
            vo.setAreaTags(s.getAreaTags());
            vo.setColorTags(s.getColorTags());
            vo.setDoorTags(s.getDoorTags());
            vo.setSoftTags(s.getSoftTags());
            vo.setPositionTags(s.getPositionTags());
            vo.setSort(s.getSort());
            vo.setPublishStatus(s.getPublishStatus());
            vo.setCreateTime(s.getCreateTime());
            vo.setUpdateTime(s.getUpdateTime());
            vo.setImageUrlFull(storageRouter.getUrl(s.getImageUrl()));
            vo.setPanoFullUrl(storageRouter.getUrl(s.getPanoUrl()));
            vo.setCoverFullUrl(storageRouter.getUrl(s.getCover()));
            vo.setStyleTagList(splitTags(s.getStyleTags()));
            vo.setAreaTagList(splitTags(s.getAreaTags()));
            vo.setColorTagList(splitTags(s.getColorTags()));
            vo.setDoorTagList(splitTags(s.getDoorTags()));
            vo.setSoftTagList(splitTags(s.getSoftTags()));
            vo.setPositionTagList(splitTags(s.getPositionTags()));
            VrMaterial m = s.getMaterialId() == null ? null : materialMap.get(s.getMaterialId());
            vo.setMaterialName(m == null ? null : m.getName());
            VrSpace sp = s.getSpaceId() == null ? null : spaceMap.get(s.getSpaceId());
            vo.setSpaceName(sp == null ? null : sp.getName());
            result.add(vo);
        }
        return result;
    }

    private List<String> splitTags(String tags) {
        if (StringUtils.isBlank(tags)) {
            return new ArrayList<>();
        }
        List<String> out = new ArrayList<>();
        for (String t : tags.split(",")) {
            String v = t.trim();
            if (!v.isEmpty()) {
                out.add(v);
            }
        }
        return out;
    }

    public VrScene selectSceneById(Long id) {
        return sceneMapper.selectById(id);
    }

    public int insertScene(VrScene scene) {
        if (scene.getMode() == null) {
            throw new BaseException("请选择 VR 模式");
        }
        scene.setKujialeUrl(normalizeKujialeUrl(scene.getKujialeUrl()));
        scene.setCreateTime(LocalDateTime.now());
        scene.setCreateBy(SecurityUtils.getUserId());
        if (scene.getSort() == null) {
            scene.setSort(0);
        }
        if (scene.getPublishStatus() == null) {
            scene.setPublishStatus(1);
        }
        return sceneMapper.insert(scene);
    }

    public int updateScene(VrScene scene) {
        if (scene.getId() == null) {
            throw new BaseException("修改 VR 场景必须指定 id");
        }
        scene.setKujialeUrl(normalizeKujialeUrl(scene.getKujialeUrl()));
        scene.setUpdateTime(LocalDateTime.now());
        scene.setUpdateBy(SecurityUtils.getUserId());
        return sceneMapper.updateById(scene);
    }

    /**
     * 校验并规范化酷家乐链接：允许为空（转 null）；非空必须是 http(s) 且域名为
     * kujiale.com 或其子域（如 yun.kujiale.com），长度不超过 1000。
     */
    private String normalizeKujialeUrl(String raw) {
        if (raw == null) {
            return null;
        }
        String url = raw.trim();
        if (url.isEmpty()) {
            return null;
        }
        if (url.length() > 1000) {
            throw new BaseException("酷家乐链接过长，最多 1000 个字符");
        }
        String scheme;
        String host;
        try {
            java.net.URI uri = new java.net.URI(url);
            scheme = uri.getScheme();
            host = uri.getHost();
        } catch (Exception e) {
            throw new BaseException("酷家乐链接格式不正确，请填写形如 https://yun.kujiale.com/design/xxx/show 的链接");
        }
        if (StringUtils.isBlank(scheme) || StringUtils.isBlank(host)
                || !("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) {
            throw new BaseException("酷家乐链接格式不正确，仅支持 http(s) 链接");
        }
        String lowerHost = host.toLowerCase();
        if (!"kujiale.com".equals(lowerHost) && !lowerHost.endsWith(".kujiale.com")) {
            throw new BaseException("酷家乐链接域名不正确，仅支持 kujiale.com 域名");
        }
        return url;
    }

    public int deleteScene(Long id) {
        return sceneMapper.deleteById(id);
    }

    // ---- 材质 ----
    public List<VrMaterial> adminMaterials(Long groupId) {
        QueryWrapper<VrMaterial> qw = new QueryWrapper<>();
        if (groupId != null) {
            qw.eq("group_id", groupId);
        }
        qw.orderByAsc("sort", "id");
        return materialMapper.selectList(qw);
    }

    public VrMaterial selectMaterialById(Long id) {
        return materialMapper.selectById(id);
    }

    public int insertMaterial(VrMaterial m) {
        m.setCreateTime(LocalDateTime.now());
        m.setCreateBy(SecurityUtils.getUserId());
        if (m.getGroupId() == null) {
            m.setGroupId(1L);
        }
        if (m.getSort() == null) {
            m.setSort(0);
        }
        if (m.getShowStatus() == null) {
            m.setShowStatus(1);
        }
        return materialMapper.insert(m);
    }

    public int updateMaterial(VrMaterial m) {
        if (m.getId() == null) {
            throw new BaseException("修改材质必须指定 id");
        }
        m.setUpdateTime(LocalDateTime.now());
        m.setUpdateBy(SecurityUtils.getUserId());
        return materialMapper.updateById(m);
    }

    public int deleteMaterial(Long id) {
        QueryWrapper<VrScene> qw = new QueryWrapper<>();
        qw.eq("material_id", id);
        if (sceneMapper.selectCount(qw) > 0) {
            throw new BaseException("该材质已被场景引用，请先调整场景");
        }
        return materialMapper.deleteById(id);
    }

    // ---- 户型 ----
    public List<VrSpace> adminSpaces() {
        QueryWrapper<VrSpace> qw = new QueryWrapper<>();
        qw.orderByAsc("sort", "id");
        return spaceMapper.selectList(qw);
    }

    public VrSpace selectSpaceById(Long id) {
        return spaceMapper.selectById(id);
    }

    public int insertSpace(VrSpace s) {
        s.setCreateTime(LocalDateTime.now());
        s.setCreateBy(SecurityUtils.getUserId());
        if (s.getSort() == null) {
            s.setSort(0);
        }
        if (s.getShowStatus() == null) {
            s.setShowStatus(1);
        }
        return spaceMapper.insert(s);
    }

    public int updateSpace(VrSpace s) {
        if (s.getId() == null) {
            throw new BaseException("修改户型必须指定 id");
        }
        s.setUpdateTime(LocalDateTime.now());
        s.setUpdateBy(SecurityUtils.getUserId());
        return spaceMapper.updateById(s);
    }

    public int deleteSpace(Long id) {
        QueryWrapper<VrScene> qw = new QueryWrapper<>();
        qw.eq("space_id", id);
        if (sceneMapper.selectCount(qw) > 0) {
            throw new BaseException("该户型已被场景引用，请先调整场景");
        }
        return spaceMapper.deleteById(id);
    }

    // ---- 筛选维度 ----
    public List<VrFilter> adminFilters(Integer mode) {
        QueryWrapper<VrFilter> qw = new QueryWrapper<>();
        if (mode != null) {
            qw.eq("mode", mode);
        }
        qw.orderByAsc("sort", "id");
        return filterMapper.selectList(qw);
    }

    public VrFilter selectFilterById(Long id) {
        return filterMapper.selectById(id);
    }

    public int insertFilter(VrFilter f) {
        if (f.getMode() == null || StringUtils.isBlank(f.getCode())) {
            throw new BaseException("请填写模式与维度编码");
        }
        QueryWrapper<VrFilter> qw = new QueryWrapper<>();
        qw.eq("mode", f.getMode());
        qw.eq("code", f.getCode().trim());
        if (filterMapper.selectCount(qw) > 0) {
            throw new BaseException("该模式下维度编码已存在：" + f.getCode());
        }
        if (f.getSort() == null) {
            f.setSort(0);
        }
        if (f.getShowStatus() == null) {
            f.setShowStatus(1);
        }
        return filterMapper.insert(f);
    }

    public int updateFilter(VrFilter f) {
        if (f.getId() == null) {
            throw new BaseException("修改筛选维度必须指定 id");
        }
        return filterMapper.updateById(f);
    }

    public int deleteFilter(Long id) {
        return filterMapper.deleteById(id);
    }
}
