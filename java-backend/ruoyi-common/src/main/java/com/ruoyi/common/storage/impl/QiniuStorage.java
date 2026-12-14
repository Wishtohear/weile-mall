package com.ruoyi.common.storage.impl;

import com.qiniu.common.QiniuException;
import com.qiniu.http.Response;
import com.qiniu.storage.BucketManager;
import com.qiniu.storage.Configuration;
import com.qiniu.storage.Region;
import com.qiniu.storage.UploadManager;
import com.qiniu.util.Auth;
import com.qiniu.util.StringMap;
import com.ruoyi.common.storage.StorageKeyUtils;
import com.ruoyi.common.storage.StorageProperties;
import com.ruoyi.common.storage.StorageService;
import com.ruoyi.common.storage.UploadToken;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * 七牛云对象存储实现。
 *
 * <p>说明：
 * <ul>
 *   <li>SDK 版本 7.19.0（官方要求 JDK 8+，与本项目一致）</li>
 *   <li>公有空间用于图片；私有空间（privateBucket）用于视频，配合签名 URL 做会员权益</li>
 *   <li>视频空间建议开启私有读，通过 {@link #getSignedUrl(String, long)} 生成时效地址</li>
 * </ul>
 *
 * @author weile
 */
@Slf4j
public class QiniuStorage implements StorageService {

    private final StorageProperties props;
    private final Auth auth;
    private final Configuration configuration;

    public QiniuStorage(StorageProperties props) {
        this.props = props;
        StorageProperties.Qiniu q = props.getQiniu();
        this.auth = Auth.create(q.getAccessKey(), q.getSecretKey());
        this.configuration = buildConfiguration(q);
    }

    /**
     * 按配置的区域构造 Configuration；未识别时使用自动探测。
     *
     * <p>使用官方推荐的 {@link Region#createWithRegionId(String)}，
     * 避免 {@code region0()/huadong()} 等已废弃方法。
     */
    private Configuration buildConfiguration(StorageProperties.Qiniu q) {
        String regionId = StringUtils.defaultString(q.getRegion()).toLowerCase();
        Region region;
        switch (regionId) {
            case "huadong":
                region = Region.createWithRegionId("z0");
                break;
            case "huabei":
                region = Region.createWithRegionId("z1");
                break;
            case "huanan":
                region = Region.createWithRegionId("z2");
                break;
            case "beimei":
                region = Region.createWithRegionId("na0");
                break;
            case "xinjiapo":
                region = Region.createWithRegionId("as0");
                break;
            case "z0":
            case "z1":
            case "z2":
            case "na0":
            case "as0":
                region = Region.createWithRegionId(regionId);
                break;
            default:
                region = Region.autoRegion();
                break;
        }
        Configuration cfg = Configuration.create(region);
        cfg.useHttpsDomains = q.isUseHttps();
        return cfg;
    }

    private StorageProperties.Qiniu cfg() {
        return props.getQiniu();
    }

    private String publicBucket() {
        return cfg().getBucket();
    }

    private String privateBucket() {
        return StringUtils.isBlank(cfg().getPrivateBucket())
                ? cfg().getBucket()
                : cfg().getPrivateBucket();
    }

    @Override
    public String upload(MultipartFile file, String biz, String contentType) {
        String ext = StorageKeyUtils.extOf(file.getOriginalFilename());
        String key = StorageKeyUtils.buildKey(biz, ext);
        try (InputStream in = file.getInputStream()) {
            upload(in, key, file.getSize(), contentType);
        } catch (Exception e) {
            log.error("[storage][qiniu] 上传失败 key={}", key, e);
            throw new RuntimeException("文件上传失败：" + e.getMessage(), e);
        }
        return key;
    }

    @Override
    public void upload(InputStream in, String key, long size, String contentType) {
        // 视频走私有空间，其余走公有空间
        String bucket = isVideoKey(key) ? privateBucket() : publicBucket();
        String token = auth.uploadToken(bucket, key);
        UploadManager uploadManager = new UploadManager(configuration);
        try {
            Response response = uploadManager.put(in, key, token, null, contentType);
            if (!response.isOK()) {
                throw new RuntimeException("七牛上传失败：" + response.error);
            }
        } catch (QiniuException e) {
            throw new RuntimeException("七牛上传异常：" + e.getMessage(), e);
        }
    }

    private boolean isVideoKey(String key) {
        String ext = StorageKeyUtils.extOf(key);
        return StorageKeyUtils.extAllowed(ext, props.getAllowedVideoExt());
    }

    @Override
    public void delete(String key) {
        String objectKey = StorageKeyUtils.toKey(key);
        if (StringUtils.isBlank(objectKey)) {
            return;
        }
        String bucket = isVideoKey(objectKey) ? privateBucket() : publicBucket();
        BucketManager bucketManager = new BucketManager(auth, configuration);
        try {
            bucketManager.delete(bucket, objectKey);
        } catch (QiniuException e) {
            // 612 = 文件不存在，视为删除成功
            if (e.code() != 612) {
                log.warn("[storage][qiniu] 删除失败 key={} code={}", objectKey, e.code());
                throw new RuntimeException("删除文件失败：" + e.getMessage(), e);
            }
        }
    }

    @Override
    public String getUrl(String key) {
        // 存量数据是完整 URL，原样返回
        if (StorageKeyUtils.isAbsoluteUrl(key)) {
            return key;
        }
        if (StringUtils.isBlank(key)) {
            return "";
        }
        return joinDomain(cfg().getDomain(), key);
    }

    @Override
    public String getSignedUrl(String key, long expireSeconds) {
        if (StorageKeyUtils.isAbsoluteUrl(key)) {
            return key;
        }
        if (StringUtils.isBlank(key)) {
            return "";
        }
        String rawUrl = joinDomain(cfg().getPrivateDomain(), key);
        return auth.privateDownloadUrl(rawUrl, expireSeconds);
    }

    @Override
    public UploadToken getUploadToken(String key, long expireSeconds) {
        StorageProperties.Qiniu q = cfg();
        String actualKey = StringUtils.isBlank(key)
                ? StorageKeyUtils.buildKey("video", "mp4")
                : key;
        String bucket = isVideoKey(actualKey) ? privateBucket() : publicBucket();

        // 锁定 key，防止前端篡改路径
        StringMap policy = new StringMap();
        policy.put("insertOnly", 1);
        long expire = expireSeconds > 0 ? expireSeconds : q.getTokenExpire();
        String token = auth.uploadToken(bucket, actualKey, expire, policy);

        UploadToken result = new UploadToken();
        result.setToken(token);
        result.setKey(actualKey);
        result.setUploadUrl(StringUtils.isBlank(q.getUploadUrl())
                ? defaultUploadUrl(q.getRegion())
                : q.getUploadUrl());
        result.setDomain(bucket.equals(publicBucket()) ? q.getDomain() : q.getPrivateDomain());
        result.setExpire(System.currentTimeMillis() / 1000 + expire);
        return result;
    }

    private String defaultUploadUrl(String region) {
        String r = StringUtils.defaultString(region).toLowerCase();
        if ("z1".equals(r)) {
            return "https://upload-z1.qiniup.com";
        }
        if ("z2".equals(r)) {
            return "https://upload-z2.qiniup.com";
        }
        if ("na0".equals(r)) {
            return "https://upload-na0.qiniup.com";
        }
        if ("as0".equals(r)) {
            return "https://upload-as0.qiniup.com";
        }
        return "https://upload.qiniup.com";
    }

    @Override
    public boolean exists(String key) {
        String objectKey = StorageKeyUtils.toKey(key);
        if (StringUtils.isBlank(objectKey)) {
            return false;
        }
        String bucket = isVideoKey(objectKey) ? privateBucket() : publicBucket();
        BucketManager bucketManager = new BucketManager(auth, configuration);
        try {
            bucketManager.stat(bucket, objectKey);
            return true;
        } catch (QiniuException e) {
            if (e.code() == 612) {
                return false;
            }
            log.warn("[storage][qiniu] stat 失败 key={} code={}", objectKey, e.code());
            return false;
        }
    }

    @Override
    public String type() {
        return "qiniu";
    }

    private String joinDomain(String domain, String key) {
        String d = StringUtils.removeEnd(StringUtils.defaultString(domain), "/");
        if (StringUtils.isBlank(d)) {
            return key;
        }
        return d + "/" + key;
    }
}
