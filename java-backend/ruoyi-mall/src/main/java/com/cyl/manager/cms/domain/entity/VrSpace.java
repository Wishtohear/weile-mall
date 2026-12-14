package com.cyl.manager.cms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseAudit;
import lombok.Data;

/**
 * VR 户型（空间）对象 cms_vr_space（S2 任务 2.6）
 *
 * @author weile
 */
@Data
@TableName("cms_vr_space")
public class VrSpace extends BaseAudit {
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 空间名，如 客厅/餐厅 */
    @Excel(name = "空间名")
    private String name;

    /** 缩略图（存key） */
    private String thumb;

    /** 面积，如 110平 */
    @Excel(name = "面积")
    private String area;

    /** 面积区间，如 100-120平 */
    @Excel(name = "面积区间")
    private String areaRange;

    /** 排序，越小越前 */
    @Excel(name = "排序")
    private Integer sort;

    /** 显示状态：0不显示 1显示 */
    @Excel(name = "显示状态")
    private Integer showStatus;
}
