package com.cyl.manager.cms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseAudit;
import lombok.Data;

/**
 * 视频系列分类对象 cms_video_category
 *
 * @author weile
 */
@Data
@TableName("cms_video_category")
public class VideoCategory extends BaseAudit {
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 父级id，0为顶级 */
    @Excel(name = "父级id")
    private Long parentId;

    /** 系列名，如 幕影系列 */
    @Excel(name = "系列名")
    private String name;

    /** 系列封面（存 key） */
    @Excel(name = "封面")
    private String cover;

    /** 排序，越小越前 */
    @Excel(name = "排序")
    private Integer sort;

    /** 显示状态：0不显示 1显示 */
    @Excel(name = "显示状态")
    private Integer showStatus;
}
