package com.cyl.manager.cms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;

/**
 * VR 筛选维度配置对象 cms_vr_filter（S2 任务 2.6）
 *
 * <p>options 存 JSON 数组：[{"value":"modern","label":"现代风格"}]。
 *
 * @author weile
 */
@Data
@TableName("cms_vr_filter")
public class VrFilter {
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 1花色模式 2空间模式 */
    @Excel(name = "模式")
    private Integer mode;

    /** 维度编码，如 style/area/color */
    @Excel(name = "编码")
    private String code;

    /** 维度名，如 风格 */
    @Excel(name = "维度名")
    private String name;

    /** 取值列表 JSON */
    private String options;

    /** 排序，越小越前 */
    @Excel(name = "排序")
    private Integer sort;

    /** 显示状态：0不显示 1显示 */
    @Excel(name = "显示状态")
    private Integer showStatus;
}
