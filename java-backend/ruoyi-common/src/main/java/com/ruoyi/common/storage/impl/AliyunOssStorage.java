package com.ruoyi.common.storage.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.ObjectMetadata;
import com.ruoyi.common.storage.StorageKeyUtils;
import com.ruoyi.common.storage.StorageProperties;
import com.ruoyi.common.storage.StorageService;
import com.ruoyi.common.storage.UploadToken;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * 阿里云 OSS 存储实现。
 *
 * <p>说明：
 * <ul>
 *   <li>配置来源改为 {@link StorageProperties.Aliyun}，不再使用 {@code @Value} 直读</li>
 *   <li>统一使用 https 拼接 URL（修正原 OssUtils.uploadArrayFile 用 http 的不一致）</li>
 *   <li>上传时设置 Content-Type（原实现缺失）</li>
 *   <li>{@link #getUrl(String)} 兼容存量完整 URL</li>
 * </ul>
 *
 * @author weile
 */
@Slf4j
public class AliyunOssStorage implements StorageService {

    private final StorageProperties props;

    public AliyunOssStorage(StorageProperties props) {
        this.props = props;
    }

    private StorageProperties.Aliyun cfg() {
        return props.getAliyun();
    }

    private OSS client() {
        StorageProperties.Aliyun c = cfg();
        return new OSSClientBuilder().build(c.getEndPoint(), c.getAccessKeyId(), c.getSecretAccessKey());
    }

    private String bucket() {
        return cfg().getBucketName();
    }

    @Override
    public String upload(MultipartFile file, String biz, String contentType) {
        String ext = StorageKeyUtils.extOf(file.getOriginalFilename());
        String key = StorageKeyUtils.buildKey(biz, ext);
        try (InputStream in = file.getInputStream()) {
            upload(in, key, file.getSize(), contentType);
        } catch (Exception e) {
            log.error("[storage][aliyun] 上传失败 key={}", key, e);
            throw new RuntimeException("文件上传失败：" + e.getMessage(), e);
        }
        return key;
    }

    @Override
    public void upload(InputStream in, String key, long size, String contentType) {
        OSS oss = client();
        try {
            ObjectMetadata meta = new ObjectMetadata();
            if (size > 0) {
                meta.setContentLength(size);
            }
            if (StringUtils.isNotBlank(contentType)) {
                meta.setContentType(contentType);
            }
            oss.putObject(bucket(), key, in, meta);
        } finally {
            oss.shutdown();
        }
    }

    @Override
    public void delete(String key) {
        String objectKey = StorageKeyUtils.toKey(key);
        if (StringUtils.isBlank(objectKey)) {
            return;
        }
        OSS oss = client();
        try {
            oss.deleteObject(bucket(), objectKey);
        } finally {
            oss.shutdown();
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
        return "https://" + bucket() + "." + cfg().getEndPoint() + "/" + key;
    }

    @Override
    public String getSignedUrl(String key, long expireSeconds) {
        // 公有读场景下与 getUrl 一致；如需私有读可在此扩展 generatePresignedUrl
        return getUrl(key);
    }

    @Override
    public UploadToken getUploadToken(String key, long expireSeconds) {
        // 阿里云直传需 STS 临时凭证，本阶段不实现，统一走后端中转
        throw new UnsupportedOperationException("阿里云 OSS 暂不支持前端直传凭证，请使用后端中转上传");
    }

    @Override
    public boolean exists(String key) {
        String objectKey = StorageKeyUtils.toKey(key);
        if (StringUtils.isBlank(objectKey)) {
            return false;
        }
        OSS oss = client();
        try {
            return oss.doesObjectExist(bucket(), objectKey);
        } finally {
            oss.shutdown();
        }
    }

    @Override
    public String type() {
        return "aliyun";
    }
}
