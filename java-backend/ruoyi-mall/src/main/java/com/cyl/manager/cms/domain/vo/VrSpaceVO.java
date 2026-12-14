package com.cyl.manager.cms.domain.vo;

import com.cyl.manager.cms.domain.entity.VrSpace;
import lombok.Data;

/**
 * VR 户型视图对象（小程序端，补完整地址）
 *
 * @author weile
 */
@Data
public class VrSpaceVO extends VrSpace {
    /** 缩略图完整地址 */
    private String thumbFull;
}
