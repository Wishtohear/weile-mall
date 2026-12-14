package com.cyl.manager.cms.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseAudit;
import lombok.Data;

/**
 * VR 材质（色卡）对象 cms_vr_material（S2 任务 2.6）
 *
 * @author weile
 */
@Data
@TableName("cms_vr_material")
public class VrMaterial extends BaseAudit {
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 所属分组id（1高光类 2哑光类） */
    private Long groupId;

    /** 分组名称，如 高光类 / 哑光类 */
    @Excel(name = "分组")
    private String groupName;

    /** 名称，如 幕影 */
    @Excel(name = "名称")
    private String name;

    /** 编号，如 PW2810-SP12 */
    @Excel(name = "编号")
    private String code;

    /** 缩略图（存key） */
    private String thumb;

    /** 纹理大图（主画布替换用，存key） */
    private String textureUrl;

    /** 排序，越小越前 */
    @Excel(name = "排序")
    private Integer sort;

    /** 显示状态：0不显示 1显示 */
    @Excel(name = "显示状态")
    private Integer showStatus;
}
