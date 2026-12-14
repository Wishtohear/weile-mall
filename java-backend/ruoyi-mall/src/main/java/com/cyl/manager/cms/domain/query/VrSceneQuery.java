package com.cyl.manager.cms.domain.query;

import lombok.Data;

/**
 * VR 场景查询对象（小程序端 / 管理端共用）
 *
 * @author weile
 */
@Data
public class VrSceneQuery {
    /** 模式：1花色 2空间 */
    private Integer mode;

    /** 材质筛选 */
    private Long materialId;

    /** 户型筛选 */
    private Long spaceId;

    /** 风格 */
    private String style;

    /** 面积区间 */
    private String areaRange;

    /** 配色 */
    private String color;

    /** 门型 */
    private String door;

    /** 软装 */
    private String soft;

    /** 部位 */
    private String position;

    /** 上架状态（管理端用） */
    private Integer publishStatus;

    /** 标题模糊（管理端用） */
    private String titleLike;

    /** 排序字段 */
    private String orderField = "sort";

    /** 排序规则 */
    private String orderSort = "asc";
}
