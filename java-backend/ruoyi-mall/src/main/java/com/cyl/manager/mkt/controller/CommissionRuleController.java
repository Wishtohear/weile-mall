package com.cyl.manager.mkt.controller;

import com.cyl.manager.mkt.domain.entity.CommissionRule;
import com.cyl.manager.mkt.mapper.CommissionRuleMapper;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.exception.base.BaseException;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 佣金规则Controller（管理端）
 *
 * @author weile
 */
@RestController
@RequestMapping("/mkt/commissionRule")
public class CommissionRuleController extends BaseController {

    @Autowired
    private CommissionRuleMapper commissionRuleMapper;

    @PreAuthorize("@ss.hasPermi('mkt:commissionRule:list')")
    @PostMapping("/list")
    public ResponseEntity<PageImpl<CommissionRule>> list(@RequestBody(required = false) CommissionRule query,
                                                         Pageable page) {
        PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<CommissionRule> qw =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        if (query != null && query.getEnableStatus() != null) {
            qw.eq("enable_status", query.getEnableStatus());
        }
        if (query != null && query.getLevel() != null) {
            qw.eq("level", query.getLevel());
        }
        qw.orderByDesc("id");
        List<CommissionRule> list = commissionRuleMapper.selectList(qw);
        long total = list instanceof Page ? ((Page<?>) list).getTotal() : list.size();
        return ResponseEntity.ok(new PageImpl<>(list, page, total));
    }

    @PreAuthorize("@ss.hasPermi('mkt:commissionRule:query')")
    @GetMapping("/{id}")
    public ResponseEntity<CommissionRule> getInfo(@PathVariable Long id) {
        return ResponseEntity.ok(commissionRuleMapper.selectById(id));
    }

    @PreAuthorize("@ss.hasPermi('mkt:commissionRule:add')")
    @Log(title = "佣金规则", businessType = BusinessType.INSERT)
    @PostMapping
    public ResponseEntity<Integer> add(@RequestBody CommissionRule rule) {
        validateRule(rule);
        rule.setCreateBy(SecurityUtils.getUserId());
        rule.setCreateTime(LocalDateTime.now());
        return ResponseEntity.ok(commissionRuleMapper.insert(rule));
    }

    @PreAuthorize("@ss.hasPermi('mkt:commissionRule:edit')")
    @Log(title = "佣金规则", businessType = BusinessType.UPDATE)
    @PutMapping
    public ResponseEntity<Integer> edit(@RequestBody CommissionRule rule) {
        if (rule.getId() == null) {
            throw new BaseException("修改佣金规则必须指定 id");
        }
        validateRule(rule);
        rule.setUpdateBy(SecurityUtils.getUserId());
        rule.setUpdateTime(LocalDateTime.now());
        return ResponseEntity.ok(commissionRuleMapper.updateById(rule));
    }

    @PreAuthorize("@ss.hasPermi('mkt:commissionRule:remove')")
    @Log(title = "佣金规则", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<Integer> remove(@PathVariable Long id) {
        return ResponseEntity.ok(commissionRuleMapper.deleteById(id));
    }

    private void validateRule(CommissionRule rule) {
        if (rule.getRate1() == null) {
            throw new BaseException("一级佣金比例不能为空");
        }
        if (rule.getRate1().doubleValue() < 0 || rule.getRate1().doubleValue() > 1) {
            throw new BaseException("一级佣金比例必须在 0 ~ 1 之间（如 0.1 表示 10%）");
        }
        if (rule.getRate2() != null
                && (rule.getRate2().doubleValue() < 0 || rule.getRate2().doubleValue() > 1)) {
            throw new BaseException("二级佣金比例必须在 0 ~ 1 之间");
        }
    }
}
