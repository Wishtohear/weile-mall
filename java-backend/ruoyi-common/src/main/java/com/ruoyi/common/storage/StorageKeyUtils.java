package com.ruoyi.common.storage;

import com.ruoyi.common.utils.uuid.UUID;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 对象存储 key 生成与归一化工具。
 *
 * <p>key 规范：{@code {biz}/{yyyy}/{MM}/{dd}/{uuid32}{ext}}
 * <p>要求：不保留原始文件名（避免中文/特殊字符/隐私泄漏），扩展名仅白名单。
 *
 * @author weile
 */
public final class StorageKeyUtils {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    private StorageKeyUtils() {
    }

    /**
     * 从原始文件名中取扩展名（小写，不含点）；无扩展名返回空串。
     */
    public static String extOf(String originalFilename) {
        if (StringUtils.isBlank(originalFilename)) {
            return "";
        }
        int idx = originalFilename.lastIndexOf('.');
        if (idx < 0 || idx == originalFilename.length() - 1) {
            return "";
        }
        return originalFilename.substring(idx + 1).toLowerCase();
    }

    /**
     * 生成 object key。
     *
     * @param biz biz 前缀，默认 image
     * @param ext 扩展名（不含点），可为空
     */
    public static String buildKey(String biz, String ext) {
        String prefix = StringUtils.isBlank(biz) ? "image" : biz;
        String uuid = UUID.randomUUID().toString().replace("-", "");
        String datePart = LocalDate.now().format(DATE_FMT);
        String suffix = StringUtils.isBlank(ext) ? "" : "." + ext;
        return prefix + "/" + datePart + "/" + uuid + suffix;
    }

    /**
     * 判断入参是否已是完整 URL。
     */
    public static boolean isAbsoluteUrl(String path) {
        if (StringUtils.isBlank(path)) {
            return false;
        }
        return path.startsWith("http://") || path.startsWith("https://");
    }

    /**
     * 去掉域名前缀，得到纯 object key；若本身已是 key 则原样返回。
     */
    public static String toKey(String pathOrUrl) {
        if (StringUtils.isBlank(pathOrUrl)) {
            return pathOrUrl;
        }
        if (!isAbsoluteUrl(pathOrUrl)) {
            return pathOrUrl;
        }
        int schemeEnd = pathOrUrl.indexOf("://");
        int pathStart = pathOrUrl.indexOf('/', schemeEnd + 3);
        return pathStart < 0 ? "" : pathOrUrl.substring(pathStart + 1);
    }

    /**
     * 校验扩展名是否在白名单内（逗号分隔，忽略大小写）。
     */
    public static boolean extAllowed(String ext, String allowedCsv) {
        if (StringUtils.isBlank(allowedCsv)) {
            return true;
        }
        if (StringUtils.isBlank(ext)) {
            return false;
        }
        String lower = ext.toLowerCase();
        for (String item : allowedCsv.split(",")) {
            if (item.trim().equalsIgnoreCase(lower)) {
                return true;
            }
        }
        return false;
    }
}
