package com.ruoyi.common.storage;

import com.ruoyi.common.storage.impl.AliyunOssStorage;
import com.ruoyi.common.storage.impl.QiniuStorage;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 对象存储装配。
 *
 * <p>两种实现同时注册为 Bean（aliyunStorage / qiniuStorage），
 * 再按 {@code storage.type} 选出一个作为默认 {@code storageService}，
 * 同时提供 {@link StorageRouter} 支持按业务路由。
 *
 * @author weile
 */
@Configuration
@EnableConfigurationProperties(StorageProperties.class)
public class StorageConfig {

    @Bean("aliyunStorage")
    public StorageService aliyunStorage(StorageProperties props) {
        return new AliyunOssStorage(props);
    }

    @Bean("qiniuStorage")
    public StorageService qiniuStorage(StorageProperties props) {
        return new QiniuStorage(props);
    }

    /**
     * 默认存储实现：由 {@code storage.type} 决定，业务直接注入本 Bean 即可。
     */
    @Bean("storageService")
    public StorageService storageService(StorageProperties props,
                                         @Qualifier("aliyunStorage") StorageService aliyunStorage,
                                         @Qualifier("qiniuStorage") StorageService qiniuStorage) {
        return "qiniu".equalsIgnoreCase(props.getType()) ? qiniuStorage : aliyunStorage;
    }

    /**
     * 按业务路由：视频走七牛，其余走默认实现。
     */
    @Bean
    public StorageRouter storageRouter(StorageProperties props,
                                       @Qualifier("storageService") StorageService storageService,
                                       @Qualifier("qiniuStorage") StorageService qiniuStorage) {
        return new StorageRouter(props, storageService, qiniuStorage);
    }
}
