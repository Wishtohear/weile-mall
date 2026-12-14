package com.cyl.manager.cms.domain.vo;

import com.cyl.manager.cms.domain.entity.VideoCategory;
import lombok.Data;

import java.util.List;

/**
 * 视频系列分类 视图对象（带 children，供管理端树形表格使用）
 *
 * @author weile
 */
@Data
public class VideoCategoryVO extends VideoCategory {
    private List<VideoCategoryVO> children;
}
