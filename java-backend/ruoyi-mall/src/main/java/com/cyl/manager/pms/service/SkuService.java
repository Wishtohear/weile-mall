package com.cyl.manager.pms.service;

import java.math.BigDecimal;
import java.util.List;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import com.cyl.manager.pms.mapper.SkuMapper;
import com.cyl.manager.pms.domain.entity.Product;
import com.cyl.manager.pms.domain.entity.Sku;
import com.cyl.manager.pms.domain.query.SkuQuery;
import com.ruoyi.common.exception.ServiceException;

/**
 * sku信息Service业务层处理
 *
 *
 * @author zcc
 */
@Service
public class SkuService {
    @Autowired
    private SkuMapper skuMapper;

    @Autowired
    private com.cyl.manager.pms.mapper.ProductMapper productMapper;

    /**
     * 查询sku信息
     *
     * @param id sku信息主键
     * @return sku信息
     */
    public Sku selectById(Long id) {
        return skuMapper.selectById(id);
    }

    /**
     * 查询sku信息列表
     *
     * @param query 查询条件
     * @param page 分页条件
     * @return sku信息
     */
    public List<Sku> selectList(SkuQuery query, Pageable page) {
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        QueryWrapper<Sku> qw = new QueryWrapper<>();
        Long productId = query.getProductId();
        if (productId != null) {
            qw.eq("product_id", productId);
        }
        String outSkuId = query.getOutSkuId();
        if (!StringUtils.isEmpty(outSkuId)) {
            qw.eq("out_sku_id", outSkuId);
        }
        BigDecimal price = query.getPrice();
        if (price != null) {
            qw.eq("price", price);
        }
        String pic = query.getPic();
        if (!StringUtils.isEmpty(pic)) {
            qw.eq("pic", pic);
        }
        String spData = query.getSpData();
        if (!StringUtils.isEmpty(spData)) {
            qw.eq("sp_data", spData);
        }
        return skuMapper.selectList(qw);
    }

    /**
     * 新增sku信息
     *
     * @param sku sku信息
     * @return 结果
     */
    public int insert(Sku sku) {
        // D10：SKU 独立端点同样要做价格校验/兜底，
        // 否则这里会以「Field 'price' doesn't have a default value」的 SQL 报错暴露给用户
        applySkuPrice(sku, null);
        sku.setCreateTime(LocalDateTime.now());
        return skuMapper.insert(sku);
    }

    /**
     * 修改sku信息
     *
     * @param sku sku信息
     * @return 结果
     */
    public int update(Sku sku) {
        // D10：同 insert，更新路径也要先校验/兜底
        // （updateById 是全字段覆盖，空价格会写成 NULL 触发非空约束）
        applySkuPrice(sku, sku == null ? null : sku.getId());
        return skuMapper.updateById(sku);
    }

    /**
     * SKU 价格校验与兜底（D10）。
     *
     * <p>{@code pms_sku.price} 是 NOT NULL 且无默认值，口径与 {@code ProductService} 一致：
     * <ul>
     *   <li>产品介绍（product_type=2，无支付、页面允许价格留空）→ 兜底为 0；</li>
     *   <li>可售商品（product_type=1 或查不到所属商品）→ 价格必填，
     *       空价格直接抛中文校验错误，不让数据库抛 SQL 异常。</li>
     * </ul>
     *
     * @param sku    SKU
     * @param dbSkuId 库中已有 SKU 的 id（更新时用于回查所属商品与原价格；新增传 null）
     */
    private void applySkuPrice(Sku sku, Long dbSkuId) {
        if (sku == null) {
            return;
        }
        Sku db = null;
        if (dbSkuId != null) {
            db = skuMapper.selectById(dbSkuId);
        }
        Long productId = sku.getProductId() != null ? sku.getProductId() : (db == null ? null : db.getProductId());
        Integer productType = null;
        if (productId != null) {
            Product product = productMapper.selectById(productId);
            if (product != null) {
                productType = product.getProductType();
            }
        }
        if (Integer.valueOf(2).equals(productType)) {
            // 产品介绍（无支付）：允许价格留空；更新时优先保留库里原价格，其次兜底 0
            if (sku.getPrice() == null) {
                sku.setPrice(db != null && db.getPrice() != null ? db.getPrice() : BigDecimal.ZERO);
            }
            return;
        }
        if (sku.getPrice() == null) {
            throw new ServiceException("商品规格的销售价格不能为空，请填写销售价格后再保存");
        }
    }

    /**
     * 删除sku信息信息
     *
     * @param id sku信息主键
     * @return 结果
     */
    public int deleteById(Long id) {
        return skuMapper.deleteById(id);
    }
}
