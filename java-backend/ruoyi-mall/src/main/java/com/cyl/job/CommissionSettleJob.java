package com.cyl.job;

import com.cyl.manager.mkt.service.DistributionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 分销佣金结算定时任务（S6 任务 6.5）。
 *
 * <p>每天凌晨 03:30 执行：把「订单完成已过售后期（规则 settle_days，缺省 15 天）」的
 * 待结算佣金流水（status=0）转为可结算（status=1），并把分销商的冻结佣金平移到已结算佣金。
 */
@Component
@Slf4j
public class CommissionSettleJob {

    @Autowired
    private DistributionService distributionService;

    /**
     * 每天 03:30 结算到期货款。
     */
    @Scheduled(cron = "30 30 3 * * ?")
    public void settleDueCommissions() {
        log.info("【佣金结算任务开始】");
        try {
            int count = distributionService.settleDueCommissions();
            log.info("【佣金结算任务结束】本次转为可结算：{} 条", count);
        } catch (Exception e) {
            log.error("【佣金结算任务异常】", e);
        }
    }
}
