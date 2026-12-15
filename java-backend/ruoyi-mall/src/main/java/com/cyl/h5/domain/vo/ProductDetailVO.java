package com.cyl.h5.domain.vo;

import com.cyl.manager.pms.domain.entity.Brand;
import com.cyl.manager.pms.domain.entity.Product;
import com.cyl.manager.pms.domain.entity.ProductParam;
import com.cyl.manager.pms.domain.entity.Sku;
import lombok.Data;

import java.util.List;

@Data
public class ProductDetailVO {
    private Product product;
    private List<Sku> skus;
    private Brand brand;
    /** 商品参数（详情页参数行，如 生产时间:20天） */
    private List<ProductParam> params;
    /** 服务保障项（来自 sys_config.mall.productService） */
    private List<ProductServiceVO> service;
    /** 详情视频完整地址（由 product.videoUrl 的 key 生成） */
    private String videoUrlFull;
    /** 详情视频封面完整地址（由 product.videoCover 的 key 生成） */
    private String videoCoverFull;
}
