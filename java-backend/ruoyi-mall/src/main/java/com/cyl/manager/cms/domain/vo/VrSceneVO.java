package com.cyl.manager.cms.domain.vo;

import com.cyl.manager.cms.domain.entity.VrScene;
import lombok.Data;

import java.util.List;

/**
 * VR 场景视图对象（小程序端）
 *
 * <p>在实体基础上补完整地址与解析后的标签数组。
 *
 * @author weile
 */
@Data
public class VrSceneVO extends VrScene {
    /** 主画布完整地址 */
    private String imageUrlFull;
    /** 全景图完整地址 */
    private String panoFullUrl;
    /** 缩略图完整地址 */
    private String coverFullUrl;
    /** 风格标签数组 */
    private List<String> styleTagList;
    /** 面积标签数组 */
    private List<String> areaTagList;
    /** 配色标签数组 */
    private List<String> colorTagList;
    /** 门型标签数组 */
    private List<String> doorTagList;
    /** 软装标签数组 */
    private List<String> softTagList;
    /** 部位标签数组 */
    private List<String> positionTagList;
    /** 关联材质名称 */
    private String materialName;
    /** 关联户型名称 */
    private String spaceName;
}
