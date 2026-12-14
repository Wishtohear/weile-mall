package com.cyl.h5.controller;

import com.cyl.manager.pms.domain.entity.ProductCategory;
import com.cyl.manager.pms.domain.vo.ProductCategoryVO;
import com.cyl.manager.pms.service.ProductCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/no-auth/category")
public class CategoryController {
    @Autowired
    private ProductCategoryService categoryService;

    @GetMapping("/all-categories")
    public ResponseEntity<List<ProductCategory>> allCategories() {
        return ResponseEntity.ok(categoryService.h5Categories());
    }

    /**
     * 分类树（小程序分类页用）。
     *
     * <p>与 {@code /all-categories} 的区别：返回嵌套 children，而不是扁平列表。
     */
    @GetMapping("/tree")
    public ResponseEntity<List<ProductCategoryVO>> tree() {
        return ResponseEntity.ok(categoryService.h5CategoryTree());
    }

    @GetMapping("/category-by-id")
    public ResponseEntity<List<ProductCategory>> getBrotherAndChild(@RequestParam Long id, @RequestParam(name = "withChild", defaultValue = "false") boolean withChild) {
        return ResponseEntity.ok(categoryService.getBrotherAndChild(id, withChild));
    }
}
