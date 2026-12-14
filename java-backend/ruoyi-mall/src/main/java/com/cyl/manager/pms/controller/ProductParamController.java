package com.cyl.manager.pms.controller;

import com.cyl.manager.pms.domain.entity.ProductParam;
import com.cyl.manager.pms.service.ProductParamService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品参数Controller（管理端）
 *
 * <p>参数用于商品/产品详情页的参数行展示，如「生产时间：20天」。
 * 随商品一起编辑，因此按 productId 整批保存，而不是单条增删改。
 *
 * @author weile
 */
@RestController
@RequestMapping("/pms/productParam")
public class ProductParamController extends BaseController {

    @Autowired
    private ProductParamService service;

    /**
     * 查询某商品的参数列表（按 sort 升序）。
     */
    @PreAuthorize("@ss.hasPermi('pms:product:query')")
    @GetMapping("/list/{productId}")
    public AjaxResult list(@PathVariable Long productId) {
        return AjaxResult.successData(service.listByProductId(productId));
    }

    /**
     * 整批保存某商品的参数（先删后插，幂等）。
     *
     * <p>不传 productId 或列表为空时，等价于清空该商品参数。
     */
    @PreAuthorize("@ss.hasPermi('pms:product:edit')")
    @PostMapping("/save/{productId}")
    public AjaxResult save(@PathVariable Long productId, @RequestBody List<ProductParam> params) {
        int rows = service.saveBatch(productId, params);
        return AjaxResult.successData(rows);
    }
}
