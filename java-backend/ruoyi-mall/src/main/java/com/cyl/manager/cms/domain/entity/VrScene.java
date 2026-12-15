package com.cyl.manager.cms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseAudit;
import lombok.Data;

/**
 * VR 场景对象 cms_vr_scene（S2 任务 2.6）
 *
 * <p>mode：1=花色模式，2=空间场景模式。主画布使用 {@code imageUrl}（存 key），
 * 展示时由 {@code StorageRouter#getUrl} 生成完整地址。
 *
 * @author weile
 */
@Data
@TableName("cms_vr_scene")
public class VrScene extends BaseAudit {
    private static final long serialVersionUID = 1L;

    /** 模式：花色 */
    public static final int MODE_PATTERN = 1;
    /** 模式：空间场景 */
    public static final int MODE_SPACE = 2;

    private Long id;

    /** 1花色模式 2空间场景模式 */
    @Excel(name = "模式")
    private Integer mode;

    /** 场景标题 */
    @Excel(name = "标题")
    private String title;

    /** 缩略图（左侧列表用，存key） */
    private String cover;

    /** 关联材质（花色模式） */
    private Long materialId;

    /** 关联户型（空间模式） */
    private Long spaceId;

    /** 主画布合成图（存key） */
    private String imageUrl;

    /** 全景图（存key，可选） */
    private String panoUrl;

    /** 酷家乐 3D/全景链接（kujiale.com 域名，可选） */
    private String kujialeUrl;

    /** 对象存储原始key */
    private String imageKey;

    /** 风格标签，逗号分隔 */
    private String styleTags;

    /** 面积标签，逗号分隔 */
    private String areaTags;

    /** 配色标签，逗号分隔 */
    private String colorTags;

    /** 门型标签，逗号分隔 */
    private String doorTags;

    /** 软装标签，逗号分隔 */
    private String softTags;

    /** 部位标签，逗号分隔 */
    private String positionTags;

    /** 排序，越小越前 */
    @Excel(name = "排序")
    private Integer sort;

    /** 上架状态：0下架 1上架 */
    @Excel(name = "上架状态")
    private Integer publishStatus;
}
