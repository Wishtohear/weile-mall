package com.cyl.manager.cms.domain.query;

import lombok.Data;

/**
 * 视频案例 查询对象
 *
 * @author weile
 */
@Data
public class VideoCaseQuery {
    /** 所属系列 精确匹配 */
    private Long categoryId;

    /** 标题 模糊匹配 */
    private String titleLike;

    /** 上架状态：0下架 1上架 精确匹配 */
    private Integer publishStatus;

    /** 是否置顶 精确匹配 */
    private Integer isTop;

    /** 角标 精确匹配 */
    private String tag;

    /** 排序字段 */
    private String orderField = "sort";

    /** 排序规则 */
    private String orderSort = "asc";

    /** 搜索关键字（匹配标题与简介） */
    private String search;
}
