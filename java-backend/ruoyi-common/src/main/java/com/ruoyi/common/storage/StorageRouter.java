package com.ruoyi.common.storage;

import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * 按业务路由的存储门面。
 *
 * <p>策略（见 docs/09 第 8 节「迁移与兼容策略」）：
 * <ul>
 *   <li>视频类业务（biz=video/cover）→ 七牛云（新数据，无历史包袱）</li>
 *   <li>图片类业务 → 默认实现（存量图片仍在阿里云，避免迁移风险）</li>
 * </ul>
 *
 * @author weile
 */
public class StorageRouter {

    private final StorageProperties props;
    private final StorageService defaultStorage;
    private final StorageService videoStorage;

    public StorageRouter(StorageProperties props,
                         StorageService defaultStorage,
                         StorageService videoStorage) {
        this.props = props;
        this.defaultStorage = defaultStorage;
        this.videoStorage = videoStorage;
    }

    /**
     * 按业务选择实现。
     */
    public StorageService forBiz(String biz) {
        return isVideoBiz(biz) ? videoStorage : defaultStorage;
    }

    private boolean isVideoBiz(String biz) {
        if (biz == null) {
            return false;
        }
        String b = biz.toLowerCase();
        return b.startsWith("video") || b.startsWith("cover");
    }

    public String upload(MultipartFile file, String biz, String contentType) {
        return forBiz(biz).upload(file, biz, contentType);
    }

    public void upload(InputStream in, String key, long size, String contentType) {
        // 按 key 前缀判断，保证与 upload 的路由一致
        String biz = key == null ? "" : key.split("/")[0];
        forBiz(biz).upload(in, key, size, contentType);
    }

    public void delete(String key) {
        String biz = key == null ? "" : key.split("/")[0];
        forBiz(biz).delete(key);
    }

    /**
     * 取公网地址。视频 key 走七牛，其余走默认实现；
     * 两边都会对完整 URL 做原样返回，所以可以安全地对存量数据调用。
     */
    public String getUrl(String key) {
        String biz = key == null ? "" : key.split("/")[0];
        return forBiz(biz).getUrl(key);
    }

    public String getSignedUrl(String key, long expireSeconds) {
        String biz = key == null ? "" : key.split("/")[0];
        return forBiz(biz).getSignedUrl(key, expireSeconds);
    }

    public UploadToken getUploadToken(String key, long expireSeconds) {
        String biz = key == null ? "" : key.split("/")[0];
        return forBiz(biz).getUploadToken(key, expireSeconds);
    }

    public boolean exists(String key) {
        String biz = key == null ? "" : key.split("/")[0];
        return forBiz(biz).exists(key);
    }

    public StorageProperties getProps() {
        return props;
    }

    /**
     * 当前默认实现类型，便于健康检查与日志。
     */
    public String defaultType() {
        return defaultStorage.type();
    }
}
