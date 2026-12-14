package com.ruoyi.common.storage;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 对象存储配置。
 *
 * <p>对应 application-dev.yml 中的 {@code storage.*} 配置块。
 *
 * @author weile
 */
@Data
@ConfigurationProperties(prefix = "storage")
public class StorageProperties {

    /** 默认实现：aliyun | qiniu */
    private String type = "aliyun";

    /** object key 统一前缀（可为空） */
    private String keyPrefix = "";

    /** 允许的图片扩展名 */
    private String allowedImageExt = "jpg,jpeg,png,webp,gif";

    /** 允许的视频扩展名 */
    private String allowedVideoExt = "mp4,mov,m4v";

    /** 图片大小上限（MB） */
    private int maxImageSizeMb = 10;

    /** 视频大小上限（MB） */
    private int maxVideoSizeMb = 500;

    private Aliyun aliyun = new Aliyun();

    private Qiniu qiniu = new Qiniu();

    @Data
    public static class Aliyun {
        private String accessKeyId;
        private String secretAccessKey;
        private String endPoint;
        private String bucketName;
    }

    @Data
    public static class Qiniu {
        private String accessKey;
        private String secretKey;
        /** 公有读空间 */
        private String bucket;
        /** 私有读空间（视频，可为空表示与 bucket 相同） */
        private String privateBucket;
        /** 公有访问域名 */
        private String domain;
        /** 私有访问域名 */
        private String privateDomain;
        /** 区域：z0 华东 / z1 华北 / z2 华南 / na0 北美 / as0 东南亚 */
        private String region = "z0";
        /** 上传域名，留空则由 SDK 自动探测 */
        private String uploadUrl;
        private boolean useHttps = true;
        private long tokenExpire = 3600;
    }
}
