package com.ruoyi.common.storage;

import lombok.Data;

/**
 * 前端直传凭证。
 *
 * @author weile
 */
@Data
public class UploadToken {

    /** 上传凭证 token */
    private String token;

    /** 该凭证对应的 object key */
    private String key;

    /** 上传地址（七牛为区域上传域名，阿里云为 bucket endpoint） */
    private String uploadUrl;

    /** 访问域名（拼接 key 后可访问，仅公有读场景有意义） */
    private String domain;

    /** 凭证过期时间戳（秒） */
    private Long expire;
}
