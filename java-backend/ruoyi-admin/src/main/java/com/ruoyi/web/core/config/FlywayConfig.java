package com.ruoyi.web.core.config;

import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.flyway.FlywayProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * Flyway 数据库版本迁移配置（手工装配）。
 *
 * <p><b>为什么不用 Spring Boot 自动配置？</b>
 * 本项目启动类排除了 {@code DataSourceAutoConfiguration}（若依自建多数据源），
 * 而 {@code FlywayAutoConfiguration} 以 {@code @ConditionalOnBean(DataSource.class)} 为前提，
 * 自动配置阶段评估时 DataSource 尚未注册 → 整块 Flyway 自动配置被跳过。
 *
 * <p><b>为什么给 Flyway 单独建数据源？</b>
 * 若复用 {@code masterDataSource}（Druid 池），在 Bean 初始化阶段 Flyway 取到的连接
 * 会被 Druid 判定为 {@code connection disabled}（实测），
 * 导致 {@code Unable to determine value for 'foreign_key_checks' variable}。
 * 因此这里用配置项单独构造一个一次性 Druid 数据源，迁移完即关闭，与业务池完全隔离。
 *
 * <p><b>执行时机保证</b>：配合 {@code FlywayDependsOnRegistrar}，
 * 让 {@code sqlSessionFactory} 依赖 {@code flyway} Bean，
 * 确保迁移一定在所有业务 SQL（含 {@code @PostConstruct} 查询）之前完成。
 *
 * @author weile
 */
@Configuration
@EnableConfigurationProperties(FlywayProperties.class)
public class FlywayConfig {

    private static final Logger log = LoggerFactory.getLogger(FlywayConfig.class);

    @Value("${spring.datasource.druid.master.url}")
    private String url;

    @Value("${spring.datasource.druid.master.username}")
    private String username;

    @Value("${spring.datasource.druid.master.password}")
    private String password;

    @Value("${spring.datasource.driverClassName:com.mysql.cj.jdbc.Driver}")
    private String driverClassName;

    /**
     * Flyway 专用数据源（独立于业务连接池）。
     *
     * <p>关键点：<b>不能用业务 Druid 数据源，也不能挂 Druid 的 wall 过滤器</b>。
     * Flyway 6 在初始化连接时会执行 {@code SELECT @@foreign_key_checks} 等系统变量查询，
     * Druid 的 wall 过滤器会把这类语句判定为不合规并断开连接，
     * 表现为 {@code Unable to determine value for 'foreign_key_checks' variable: connection disabled}。
     *
     * <p>因此这里使用轻量的 {@code SimpleDriverDataSource}（Spring JDBC 自带，
     * 每次 getConnection 直接向驱动要连接，无池化、无过滤器），
     * 迁移完成后由 Flyway 释放，与业务池完全隔离。
     */
    private DataSource flywayDataSource() {
        try {
            Class<?> clazz = Class.forName(driverClassName);
            if (!java.sql.Driver.class.isAssignableFrom(clazz)) {
                throw new IllegalStateException("配置的驱动类未实现 java.sql.Driver：" + driverClassName);
            }
            @SuppressWarnings("unchecked")
            Class<? extends java.sql.Driver> driverClass = (Class<? extends java.sql.Driver>) clazz;
            org.springframework.jdbc.datasource.SimpleDriverDataSource ds =
                    new org.springframework.jdbc.datasource.SimpleDriverDataSource();
            ds.setDriverClass(driverClass);
            ds.setUrl(url);
            ds.setUsername(username);
            ds.setPassword(password);
            return ds;
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Flyway 数据源驱动加载失败：" + driverClassName, e);
        }
    }

    /**
     * Flyway 实例：{@code initMethod = "migrate"} 保证 Bean 初始化时同步执行迁移。
     */
    @Bean(initMethod = "migrate")
    public Flyway flyway(FlywayProperties properties) {
        DataSource ds = flywayDataSource();
        log.info("[flyway] 初始化：url={} locations={} baselineOnMigrate={} validateOnMigrate={}",
                url, properties.getLocations(), properties.isBaselineOnMigrate(),
                properties.isValidateOnMigrate());

        return Flyway.configure()
                .dataSource(ds)
                .locations(properties.getLocations().toArray(new String[0]))
                .baselineOnMigrate(properties.isBaselineOnMigrate())
                .baselineVersion(properties.getBaselineVersion())
                .table(properties.getTable())
                .encoding(properties.getEncoding().name())
                .validateOnMigrate(properties.isValidateOnMigrate())
                .outOfOrder(properties.isOutOfOrder())
                .cleanDisabled(properties.isCleanDisabled())
                .load();
    }
}
