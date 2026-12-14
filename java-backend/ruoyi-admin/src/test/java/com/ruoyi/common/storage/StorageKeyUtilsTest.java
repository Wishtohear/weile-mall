package com.ruoyi.common.storage;

import org.junit.Assert;
import org.junit.Test;

import java.util.regex.Pattern;

/**
 * 存储层纯逻辑测试（不依赖外部服务）。
 *
 * <p>覆盖 docs/09 与 docs/10 中的关键验收点：
 * <ul>
 *   <li>key 生成规范：{@code {biz}/{yyyy}/{MM}/{dd}/{uuid32}{ext}}</li>
 *   <li>存量完整 URL 兼容（getUrl 原样返回）</li>
 *   <li>URL → key 反解</li>
 *   <li>扩展名白名单校验</li>
 * </ul>
 *
 * @author weile
 */
public class StorageKeyUtilsTest {

    private static final Pattern KEY_PATTERN =
            Pattern.compile("^image/\\d{4}/\\d{2}/\\d{2}/[0-9a-f]{32}\\.jpg$");

    @Test
    public void buildKey_shouldFollowNamingRule() {
        String key = StorageKeyUtils.buildKey("image", "jpg");
        // 规范：biz/yyyy/MM/dd/uuid32.ext，且不含原始文件名
        Assert.assertTrue("key 不符合规范: " + key, KEY_PATTERN.matcher(key).matches());
    }

    @Test
    public void buildKey_shouldNotContainOriginalFileName() {
        String key = StorageKeyUtils.buildKey("video", "mp4");
        Assert.assertFalse("key 不应包含中文或原始文件名", key.contains("测试"));
        Assert.assertTrue(key.startsWith("video/"));
        Assert.assertTrue(key.endsWith(".mp4"));
    }

    @Test
    public void buildKey_shouldUseImageAsDefaultBiz() {
        String key = StorageKeyUtils.buildKey(null, "png");
        Assert.assertTrue(key.startsWith("image/"));
    }

    @Test
    public void extOf_shouldExtractLowercaseExtension() {
        Assert.assertEquals("jpg", StorageKeyUtils.extOf("photo.JPG"));
        Assert.assertEquals("mp4", StorageKeyUtils.extOf("a/b/c.MP4"));
        Assert.assertEquals("", StorageKeyUtils.extOf("noext"));
        Assert.assertEquals("", StorageKeyUtils.extOf(null));
        Assert.assertEquals("", StorageKeyUtils.extOf("end."));
    }

    @Test
    public void isAbsoluteUrl_shouldDetectHttpAndHttps() {
        Assert.assertTrue(StorageKeyUtils.isAbsoluteUrl("https://cdn.example.com/a/b.jpg"));
        Assert.assertTrue(StorageKeyUtils.isAbsoluteUrl("http://cdn.example.com/a/b.jpg"));
        Assert.assertFalse(StorageKeyUtils.isAbsoluteUrl("image/2026/12/14/a.jpg"));
        Assert.assertFalse(StorageKeyUtils.isAbsoluteUrl(""));
        Assert.assertFalse(StorageKeyUtils.isAbsoluteUrl(null));
    }

    @Test
    public void toKey_shouldStripDomain() {
        Assert.assertEquals("2026/12/14/a.jpg",
                StorageKeyUtils.toKey("https://bucket.oss-cn-shenzhen.aliyuncs.com/2026/12/14/a.jpg"));
        Assert.assertEquals("video/2026/12/14/a.mp4",
                StorageKeyUtils.toKey("https://cdn.example.com/video/2026/12/14/a.mp4"));
        // 已是 key 时原样返回
        Assert.assertEquals("image/a.jpg", StorageKeyUtils.toKey("image/a.jpg"));
    }

    @Test
    public void extAllowed_shouldMatchCsvListIgnoringCase() {
        String allowed = "jpg,jpeg,png,webp,gif";
        Assert.assertTrue(StorageKeyUtils.extAllowed("jpg", allowed));
        Assert.assertTrue(StorageKeyUtils.extAllowed("JPG", allowed));
        Assert.assertTrue(StorageKeyUtils.extAllowed("png", allowed));
        Assert.assertFalse(StorageKeyUtils.extAllowed("exe", allowed));
        Assert.assertFalse(StorageKeyUtils.extAllowed("", allowed));
        // 空白名单表示不限制
        Assert.assertTrue(StorageKeyUtils.extAllowed("anything", ""));
    }

    @Test
    public void extAllowed_shouldRejectVideoWhenOnlyImageAllowed() {
        String imageOnly = "jpg,jpeg,png,webp,gif";
        Assert.assertFalse(StorageKeyUtils.extAllowed("mp4", imageOnly));
        String videoAllowed = "mp4,mov,m4v";
        Assert.assertTrue(StorageKeyUtils.extAllowed("mp4", videoAllowed));
    }
}
