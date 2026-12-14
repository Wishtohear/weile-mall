package com.cyl.manager.pms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cyl.manager.pms.domain.entity.ProductParam;
import com.cyl.manager.pms.mapper.ProductParamMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 商品参数Service业务层处理
 *
 * @author weile
 */
@Service
public class ProductParamService {

    @Autowired
    private ProductParamMapper productParamMapper;

    /**
     * 查询某商品的参数列表（按 sort 升序、id 升序）。
     */
    public List<ProductParam> listByProductId(Long productId) {
        if (productId == null) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<ProductParam> qw = new LambdaQueryWrapper<>();
        qw.eq(ProductParam::getProductId, productId);
        qw.orderByAsc(ProductParam::getSort, ProductParam::getId);
        return productParamMapper.selectList(qw);
    }

    /**
     * 整批保存：先删该商品的全部参数，再按传入顺序插入。
     *
     * <p>用「先删后插」而不是逐条 diff，是因为参数量少（通常 3-10 条），
     * 且前端是整体编辑后一次提交，diff 逻辑复杂且容易出错。
     *
     * @param productId 商品id
     * @param params    参数列表（可为 null，表示清空）
     * @return 实际写入条数
     */
    @Transactional(rollbackFor = Exception.class)
    public int saveBatch(Long productId, List<ProductParam> params) {
        if (productId == null) {
            return 0;
        }
        LambdaQueryWrapper<ProductParam> del = new LambdaQueryWrapper<>();
        del.eq(ProductParam::getProductId, productId);
        productParamMapper.delete(del);

        if (params == null || params.isEmpty()) {
            return 0;
        }
        int rows = 0;
        int index = 1;
        for (ProductParam p : params) {
            // 参数名为空的直接跳过，避免脏数据
            if (p == null || StringUtils.isBlank(p.getParamName())) {
                continue;
            }
            p.setId(null);
            p.setProductId(productId);
            if (p.getSort() == null) {
                p.setSort(index);
            }
            p.setCreateTime(LocalDateTime.now());
            rows += productParamMapper.insert(p);
            index++;
        }
        return rows;
    }
}
