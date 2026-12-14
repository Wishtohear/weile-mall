package com.ruoyi.common.storage;

import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * 对象存储统一抽象层。
 *
 * <p>设计约定（见 docs/09-七牛云对象存储对接方案.md）：
 * <ul>
 *   <li>业务层只依赖本接口，不感知阿里云 OSS / 七牛云等具体厂商</li>
 *   <li>数据库建议存 object key（如 {@code video/2026/12/14/xxx.mp4}），展示时再生成 URL</li>
 *   <li>{@link #getUrl(String)} 必须兼容存量数据：入参已是 http(s) 开头时原样返回</li>
 * </ul>
 *
 * @author weile
 */
public interface StorageService {

    /**
     * 上传 MultipartFile，返回 object key（不含域名）。
     *
     * @param file        待上传文件
     * @param biz         业务前缀，如 image / video / cover / vr
     * @param contentType 内容类型，可为 null 由实现自行推断
     * @return object key
     */
    String upload(MultipartFile file, String biz, String contentType);

    /**
     * 上传流。
     *
     * @param in          输入流（调用方负责关闭）
     * @param key         object key
     * @param size        字节数，未知传 -1
     * @param contentType 内容类型，可为 null
     */
    void upload(InputStream in, String key, long size, String contentType);

    /**
     * 删除对象。
     *
     * @param key object key 或完整 URL（实现在内部做归一化）
     */
    void delete(String key);

    /**
     * 获取公网访问地址（公有读场景）。
     * <p>入参若已是 http(s) 开头则原样返回，用于兼容历史完整 URL 数据。
     *
     * @param key object key 或完整 URL
     * @return 完整访问地址
     */
    String getUrl(String key);

    /**
     * 获取带时效的私有访问地址（私有读场景，如会员下载）。
     *
     * @param key            object key
     * @param expireSeconds  有效秒数
     * @return 签名后的完整地址
     */
    String getSignedUrl(String key, long expireSeconds);

    /**
     * 生成前端直传凭证（大文件/视频推荐）。
     *
     * @param key           object key，为空表示由实现生成
     * @param expireSeconds 凭证有效秒数
     * @return 直传凭证信息
     */
    UploadToken getUploadToken(String key, long expireSeconds);

    /**
     * 判断对象是否存在。
     */
    boolean exists(String key);

    /**
     * 当前实现的类型标识，如 aliyun / qiniu。
     */
    String type();
}
