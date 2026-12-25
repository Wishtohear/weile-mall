package com.cyl.manager.pms.service;

import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cyl.h5.domain.vo.ProductDetailVO;
import com.cyl.h5.domain.vo.ProductServiceVO;
import com.cyl.manager.pms.convert.ProductConvert;
import com.cyl.manager.pms.domain.entity.Sku;
import com.cyl.manager.pms.domain.entity.ProductParam;
import com.cyl.manager.pms.mapper.BrandMapper;
import com.cyl.manager.pms.mapper.ProductParamMapper;
import com.cyl.manager.pms.mapper.SkuMapper;
import com.cyl.manager.pms.domain.vo.ProductVO;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import com.cyl.manager.pms.mapper.ProductMapper;
import com.cyl.manager.pms.domain.entity.Product;
import com.cyl.manager.pms.domain.entity.ProductCategory;
import com.cyl.manager.pms.mapper.ProductCategoryMapper;
import com.cyl.manager.pms.domain.query.ProductQuery;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品信息Service业务层处理
 *
 *
 * @author zcc
 */
@Service
@Slf4j
public class ProductService {
    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private SkuMapper skuMapper;
    @Autowired
    private BrandMapper brandMapper;
    @Autowired
    private ProductParamMapper productParamMapper;
    @Autowired
    private ProductCategoryMapper productCategoryMapper;
    @Autowired
    private ProductConvert convert;
    @Autowired
    private com.ruoyi.common.storage.StorageRouter storageRouter;
    @Autowired
    private com.ruoyi.system.service.ISysConfigService sysConfigService;

    /** 服务保障配置项（sys_config.mall.productService） */
    private static final String CFG_PRODUCT_SERVICE = "mall.productService";

    /**
     * 查询商品信息
     *
     * @param id 商品信息主键
     * @return 商品信息
     */
    public ProductVO selectById(Long id) {
        Product product = productMapper.selectById(id);
        ProductVO productVO = convert.do2vo(product);
        QueryWrapper<Sku> qw = new QueryWrapper<>();
        qw.eq("product_id", product.getId());
        List<Sku> skus = skuMapper.selectList(qw);
        productVO.setSkuList(skus);
        return productVO;
    }

    /**
     * 查询商品信息列表
     *
     * @param query 查询条件
     * @param page 分页条件
     * @return 商品信息
     */
    public List<Product> selectList(ProductQuery query, Pageable page) {
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        QueryWrapper<Product> qw = new QueryWrapper<>();
        if (StringUtils.isNoneEmpty(query.getOrderField())){
            if (StringUtils.isNotEmpty(query.getOrderSort()) && "desc".equalsIgnoreCase(query.getOrderSort())) {
                qw.orderByDesc(query.getOrderField());
            } else {
                qw.orderByAsc(query.getOrderField());
            }
        }else {
            qw.orderByDesc("publish_status");
            qw.orderByAsc("sort");
        }
        Long categoryId = query.getCategoryId();
        if (categoryId != null) {
            qw.eq("category_id", categoryId);
        }
        Integer productType = query.getProductType();
        if (productType != null) {
            qw.eq("product_type", productType);
        }
        Long seriesId = query.getSeriesId();
        if (seriesId != null) {
            qw.eq("series_id", seriesId);
        }
        Integer publishStatus = query.getPublishStatus();
        if (publishStatus != null) {
            qw.eq("publish_status", publishStatus);
        }
        String search = query.getSearch();
        if (StringUtils.isNoneEmpty(search)){
            String kw = search.trim();
            qw.and(w -> w.like("name", kw).or().like("out_product_id", kw));
        }
        if (CollectionUtil.isNotEmpty(query.getExcludeProductIds())) {
            qw.notIn("id",query.getExcludeProductIds());
        }
        if (CollectionUtil.isNotEmpty(query.getIds())) {
            qw.in("id",query.getIds());
        }
        return productMapper.selectList(qw);
    }

    /**
     * 新增商品信息
     *
     * @param productVO 商品信息
     * @return 结果
     */
    @Transactional
    public int insert(ProductVO productVO) {

        Product product = convert.vo2do(productVO);
        product.setCreateTime(LocalDateTime.now());
        // Q3（docs/19 §6 暂定方案）：seriesId 未指定时按一级分类自动推导
        if (product.getSeriesId() == null) {
            product.setSeriesId(resolveSeriesId(product.getCategoryId()));
        }
        List<Sku> skuList = productVO.getSkuList();
        // D10：可售商品（productType=1）的 SKU 价格是必填。
        // 前端表单会拦（AddProduct.vue 的 required 规则），但直连接口会带着空价进来，
        // 这里给出明确的校验错误，而不是让数据库报
        // 「Field 'price' doesn't have a default value」这种 500。
        validateSkuPrice(skuList, product.getProductType());
        productMapper.insert(product);
        if(skuList!=null){
            skuList.forEach(sku -> {
                sku.setProductId(product.getId());
                sku.setCreateTime(LocalDateTime.now());
                // D10：pms_sku.price 是 NOT NULL 且无默认值。
                // 只有产品介绍（productType=2，无支付、页面允许价格留空）才兜底为 0，
                // 避免整单 INSERT 回滚；普通可售商品空价格仍按必填报错。
                normalizeSkuPrice(sku, product.getProductType());
                skuMapper.insert(sku);
            });
        }
        return 1;
    }

    /**
     * 修改商品信息
     *
     * @param productVO 商品信息
     * @return 结果
     */
    @Transactional
    public int update(ProductVO productVO) {
        Product dbProduct = productMapper.selectById(productVO.getId());
        // Q1（docs/19 §2.4）：产品介绍（productType=2）不要求 SKU，null 统一按空列表处理
        List<Sku> skuListInput = productVO.getSkuList() == null ? new ArrayList<>() : productVO.getSkuList();
        List<Long> idList = skuListInput.stream().filter(it -> it.getId() != null).map(it -> it.getId()).collect(Collectors.toList());
        if (dbProduct == null) {
            return 0;
        }
        Long userId = SecurityUtils.getUserId();
        Product product = convert.vo2do(productVO);
        // D10：SKU 价格兜底只对产品介绍生效，取提交的商品类型（未提交时回退库里的类型）
        Integer productType = product.getProductType() != null ? product.getProductType() : dbProduct.getProductType();
        // D10：同 insert，可售商品空价格给出明确校验错误
        validateSkuPrice(skuListInput, productType);
        if (product.getSeriesId() == null) {
            product.setSeriesId(resolveSeriesId(product.getCategoryId()));
        }
        product.setUpdateBy(userId);
        product.setUpdateTime(LocalDateTime.now());
        productMapper.updateById(product);
        //查找库中所有的sku
        Map<String,Object> map = new HashMap<>();
        map.put("product_id", product.getId());
        Map<Long, Sku> skuMap = skuMapper.selectByMap(map).stream().collect(Collectors.toMap(it -> it.getId(), it -> it));
        //针对已有的进行编辑
        List<Sku> updateList = skuListInput.stream().filter(it -> it.getId() != null).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(updateList)) {
            log.info("共有{}个sku需要修改，{}，productId：{}",updateList.size(), JSONUtil.toJsonStr(updateList),productVO.getId());
            updateList.forEach(it->{
                Sku sku = skuMap.get(it.getId());
                sku.setUpdateBy(SecurityUtils.getUserId());
                sku.setUpdateTime(LocalDateTime.now());
                // D10：更新时同样兜底空价格（updateById 为全字段覆盖，空值会写成 NULL 触发非空约束）
                normalizeSkuPrice(it, productType);
                sku.setPrice(it.getPrice());
                sku.setSpData(it.getSpData());
                sku.setPic(it.getPic());
                sku.setOutSkuId(it.getOutSkuId());
                sku.setStock(it.getStock());
                skuMapper.updateById(sku);
            });
        }
        //针对没有的进行新增
        List<Sku> addList = skuListInput.stream().filter(it -> it.getId() == null).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(addList)) {
            log.info("共有{}个sku需要新增，{}，productId：{}",addList.size(), JSONUtil.toJsonStr(addList),productVO.getId());
            addList.forEach(sku -> {
                sku.setProductId(product.getId());
                sku.setCreateTime(LocalDateTime.now());
                normalizeSkuPrice(sku, productType);
                skuMapper.insert(sku);
            });
        }
        //删除
        List<Long> deleteIds = skuMap.keySet().stream().filter(it -> !idList.contains(it)).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(deleteIds)) {
            log.info("共有{}个sku需要删除，{}，productId：{}",deleteIds.size(), JSONUtil.toJsonStr(deleteIds),productVO.getId());
            skuMapper.deleteBatchIds(deleteIds);
        }
        return 1;
    }

    /**
     * SKU 价格校验（D10）。
     *
     * <p>{@code pms_sku.price} 是 NOT NULL 且无默认值：
     * <ul>
     *   <li>产品介绍（productType=2）无支付，管理端允许价格留空 → 落库前兜底为 0
     *       （见 {@link #normalizeSkuPrice(Sku, Integer)}）；</li>
     *   <li>可售商品（productType=1）价格必填 → 这里直接抛明确的校验错误，
     *       避免直连接口时数据库抛「Field 'price' doesn't have a default value」这种 500。</li>
     * </ul>
     *
     * @param skuList     SKU 列表
     * @param productType 商品类型：1=商城商品，2=产品介绍
     */
    private void validateSkuPrice(List<Sku> skuList, Integer productType) {
        if (CollectionUtil.isEmpty(skuList) || Integer.valueOf(2).equals(productType)) {
            // 产品介绍（无支付）或没有 SKU 行：不需要校验
            return;
        }
        boolean hasEmptyPrice = skuList.stream().anyMatch(it -> it == null || it.getPrice() == null);
        if (hasEmptyPrice) {
            throw new ServiceException("商品规格的销售价格不能为空，请填写销售价格后再保存");
        }
    }

    /**
     * SKU 价格兜底（D10，**仅限产品介绍**）。
     *
     * <p>{@code pms_sku.price} 是 NOT NULL 且无默认值。产品介绍（productType=2）无支付，
     * 管理端对该类型不校验价格，新增/编辑时价格可能为空；
     * MyBatis-Plus 会跳过 null 字段，INSERT 时数据库直接报
     * 「Field 'price' doesn't have a default value」→ 整个事务回滚 → 保存必然失败。
     *
     * <p>因此**只有产品介绍**把空价格兜底为 0（语义上就是「无价」）；普通可售商品
     * （productType=1）价格仍是必填，空价格不兜底、照旧由表单校验拦下，避免把「忘填价」
     * 的商品静默存成 0 元。不依赖改表结构。
     *
     * @param sku         SKU
     * @param productType 商品类型：1=商城商品，2=产品介绍
     */
    private void normalizeSkuPrice(Sku sku, Integer productType) {
        if (sku == null) {
            return;
        }
        if (!Integer.valueOf(2).equals(productType)) {
            // 可售商品：价格必填，不兜底
            return;
        }
        if (sku.getPrice() == null) {
            sku.setPrice(BigDecimal.ZERO);
        }
    }

    /**
     * 按分类向上回溯到一级分类 id（series_id 自动推导）。
     *
     * <p>依据 docs/19 Q3 暂定方案：seriesId 不强制手填，默认取所选分类的一级分类；
     * 显式传入的值不覆盖。最多回溯 10 层，避免脏数据导致死循环。
     */
    private Long resolveSeriesId(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        Long currentId = categoryId;
        for (int i = 0; i < 10; i++) {
            ProductCategory category = productCategoryMapper.selectById(currentId);
            if (category == null) {
                return currentId;
            }
            Long parentId = category.getParentId();
            if (parentId == null || parentId == 0L) {
                return category.getId();
            }
            currentId = parentId;
        }
        return currentId;
    }

    /**
     * 删除商品信息信息
     *
     * @param id 商品信息主键
     * @return 结果
     */
    public int deleteById(Long id) {
        return productMapper.deleteById(id);
    }

    public ProductDetailVO queryDetail(Long id) {
        ProductDetailVO res = new ProductDetailVO();
        Product d = productMapper.selectById(id);
        res.setProduct(d);
        LambdaQueryWrapper<Sku> qw = new LambdaQueryWrapper<>();
        qw.eq(Sku::getProductId, id);
        res.setSkus(skuMapper.selectList(qw));
        if (d.getBrandId() != null) {
            res.setBrand(brandMapper.selectById(d.getBrandId()));
        }
        LambdaQueryWrapper<ProductParam> paramQw = new LambdaQueryWrapper<>();
        paramQw.eq(ProductParam::getProductId, id);
        paramQw.orderByAsc(ProductParam::getSort);
        res.setParams(productParamMapper.selectList(paramQw));
        // 视频字段库里存 key，出参补完整地址（兼容历史完整 URL）
        res.setVideoUrlFull(storageRouter.getUrl(d.getVideoUrl()));
        res.setVideoCoverFull(storageRouter.getUrl(d.getVideoCover()));
        res.setService(loadServices());
        return res;
    }

    /**
     * 读取服务保障配置（sys_config.mall.productService）。
     * 配置缺失/非法 JSON 降级为空列表，不影响详情主流程；图标补完整地址。
     */
    private List<ProductServiceVO> loadServices() {
        List<ProductServiceVO> result = new ArrayList<>();
        String json = sysConfigService.selectConfigByKey(CFG_PRODUCT_SERVICE);
        if (StringUtils.isBlank(json)) {
            return result;
        }
        try {
            List<ProductServiceVO> list = com.alibaba.fastjson.JSON.parseArray(json, ProductServiceVO.class);
            if (list == null) {
                return result;
            }
            for (ProductServiceVO it : list) {
                if (it == null) {
                    continue;
                }
                it.setImageFull(storageRouter.getUrl(it.getImage()));
                result.add(it);
            }
        } catch (Exception e) {
            log.warn("[product] 配置 {} 解析失败，服务保障已降级为空：{}", CFG_PRODUCT_SERVICE, e.getMessage());
            return new ArrayList<>();
        }
        return result;
    }
}
