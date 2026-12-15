package com.cyl.h5.domain.vo;

import lombok.Data;

/**
 * 商品详情服务保障项（来自 sys_config.mall.productService）。
 *
 * <p>与小程序 {@code detail-cell-service.vue} 所需结构一致：
 * {@code {id, name, description, image}}；{@code imageFull} 为补全后的完整地址。
 *
 * @author weile
 */
@Data
public class ProductServiceVO {
    /** 标识（前端列表 key） */
    private Long id;
    /** 保障名称，如 正品保障 */
    private String name;
    /** 保障说明 */
    private String description;
    /** 图标（原值：对象存储 key 或完整 URL） */
    private String image;
    /** 图标完整地址（展示用） */
    private String imageFull;
}
