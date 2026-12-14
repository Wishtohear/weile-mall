package com.cyl.manager.statistics.controller;


import com.cyl.manager.statistics.domain.query.GoodsStatisticsQuery;
import com.cyl.manager.statistics.domain.query.OrderStatisticsQuery;
import com.cyl.manager.statistics.domain.vo.MemberAndCartStatisticsVO;
import com.cyl.manager.statistics.domain.vo.OrderAndAftersaleStatisticsVO;
import com.cyl.manager.statistics.domain.vo.OrderStatisticsVO;
import com.cyl.manager.statistics.domain.vo.ProductTopVO;
import com.cyl.manager.statistics.service.IndexStatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理端,首页统计数据接口
 *
 * <p>权限说明：该接口被管理端首页看板直接调用，没有独立菜单权限码，
 * 因此统一要求「已登录」（{@code @ss.hasPermi('')} 不适用，改用 isAuthenticated）。
 *
 * @author zhangcheng
 * @since 2023/05/15 13:53
 */
@Slf4j
@RestController
@RequestMapping("/dev/statistics/index")
public class IndexStatisticsManagerController {

    /**
     * 首页统计
     */
    @Autowired
    private IndexStatisticsService indexStatisticsService;

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/goodsStatistics")
    public ResponseEntity<List<ProductTopVO>> goodsStatistics(@Validated GoodsStatisticsQuery goodsStatisticsQuery) {

        return ResponseEntity.ok(indexStatisticsService.goodsStatistics(goodsStatisticsQuery));
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/orderStatistics")
    public ResponseEntity<List<OrderStatisticsVO>> orderStatistics(@RequestBody OrderStatisticsQuery param) {
        return ResponseEntity.ok(indexStatisticsService.orderStatistics(param));
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/memberAndCart/statistics")
    public ResponseEntity<MemberAndCartStatisticsVO> statMemberAndCart(){
        return ResponseEntity.ok(indexStatisticsService.statMemberAndCart());
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/order/aftersale/statistics")
    public ResponseEntity<OrderAndAftersaleStatisticsVO> orderAndAftersaleStatistics(){
        return ResponseEntity.ok(indexStatisticsService.orderAndAftersaleStatistics());
    }

}
