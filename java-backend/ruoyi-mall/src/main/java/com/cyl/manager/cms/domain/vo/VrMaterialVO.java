package com.cyl.manager.cms.domain.vo;

import com.cyl.manager.cms.domain.entity.VrMaterial;
import lombok.Data;

/**
 * VR 材质视图对象（小程序端，补完整地址）
 *
 * @author weile
 */
@Data
public class VrMaterialVO extends VrMaterial {
    /** 缩略图完整地址 */
    private String thumbFull;
    /** 纹理大图完整地址 */
    private String textureFull;
}
