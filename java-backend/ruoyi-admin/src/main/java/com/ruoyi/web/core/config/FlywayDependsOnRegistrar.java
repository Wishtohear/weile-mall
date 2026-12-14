package com.ruoyi.web.core.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 保证 Flyway 迁移早于任何业务 SQL 执行。
 *
 * <p>原理：给 MyBatis 的 {@code SqlSessionFactory} Bean 定义追加 {@code depends-on=flyway}。
 * 由于所有 Mapper 都依赖 SqlSessionFactory，而 SqlSessionFactory 又依赖 flyway，
 * 因此迁移一定在所有业务 SQL（包括 {@code @PostConstruct} 里的查询）之前完成。
 *
 * <p>这解决了「{@code SysConfigServiceImpl.@PostConstruct} 先于 Flyway 执行，
 * 查询 {@code sys_config} 表不存在导致启动中断」的问题。
 *
 * @author weile
 */
@Configuration
public class FlywayDependsOnRegistrar {

    private static final Logger log = LoggerFactory.getLogger(FlywayDependsOnRegistrar.class);

    @Bean
    public static BeanFactoryPostProcessor flywayDependsOnPostProcessor() {
        return new BeanFactoryPostProcessor() {
            @Override
            public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) {
                if (!(beanFactory instanceof BeanDefinitionRegistry)) {
                    return;
                }
                BeanDefinitionRegistry registry = (BeanDefinitionRegistry) beanFactory;
                String[] names = registry.getBeanDefinitionNames();
                int patched = 0;
                for (String name : names) {
                    if (!"sqlSessionFactory".equals(name)) {
                        continue;
                    }
                    org.springframework.beans.factory.config.BeanDefinition bd =
                            registry.getBeanDefinition(name);
                    if (bd instanceof AbstractBeanDefinition) {
                        AbstractBeanDefinition abd = (AbstractBeanDefinition) bd;
                        String[] existing = abd.getDependsOn();
                        if (existing == null || existing.length == 0) {
                            abd.setDependsOn("flyway");
                        } else {
                            boolean has = false;
                            for (String d : existing) {
                                if ("flyway".equals(d)) {
                                    has = true;
                                    break;
                                }
                            }
                            if (!has) {
                                String[] merged = new String[existing.length + 1];
                                System.arraycopy(existing, 0, merged, 0, existing.length);
                                merged[existing.length] = "flyway";
                                abd.setDependsOn(merged);
                            }
                        }
                        patched++;
                    }
                }
                log.info("[flyway] 已为 {} 个 SqlSessionFactory 追加 depends-on=flyway", patched);
            }
        };
    }
}
