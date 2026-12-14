package com.ruoyi.common.storage;

import com.ruoyi.common.storage.impl.AliyunOssStorage;
import com.ruoyi.common.storage.impl.QiniuStorage;
import org.junit.Assert;
import org.junit.Test;

/**
 * 存储路由与 URL 兼容测试（不依赖外部服务、不发起网络请求）。
 *
 * @author weile
 */
public class StorageRouterTest {

    private StorageProperties buildProps() {
        StorageProperties props = new StorageProperties();
        props.setType("aliyun");

        StorageProperties.Aliyun aliyun = new StorageProperties.Aliyun();
        aliyun.setAccessKeyId("ak");
        aliyun.setSecretAccessKey("sk");
        aliyun.setEndPoint("oss-cn-shenzhen.aliyuncs.com");
        aliyun.setBucketName("weile-test");
        props.setAliyun(aliyun);

        StorageProperties.Qiniu qiniu = new StorageProperties.Qiniu();
        qiniu.setAccessKey("qak");
        qiniu.setSecretKey("qsk");
        qiniu.setBucket("weile-image");
        qiniu.setPrivateBucket("weile-video");
        qiniu.setDomain("https://img.example.com");
        qiniu.setPrivateDomain("https://video.example.com");
        qiniu.setRegion("z0");
        props.setQiniu(qiniu);
        return props;
    }

    @Test
    public void aliyunGetUrl_shouldReturnOriginalWhenInputIsAbsoluteUrl() {
        StorageProperties props = buildProps();
        AliyunOssStorage storage = new AliyunOssStorage(props);

        // 存量数据（阿里云完整 URL）必须原样返回，不能二次拼接域名
        String legacy = "https://old-bucket.oss-cn-shenzhen.aliyuncs.com/2022/08/abc.jpg";
        Assert.assertEquals(legacy, storage.getUrl(legacy));
    }

    @Test
    public void aliyunGetUrl_shouldJoinBucketAndEndpointForKey() {
        StorageProperties props = buildProps();
        AliyunOssStorage storage = new AliyunOssStorage(props);

        String url = storage.getUrl("image/2026/12/14/a.jpg");
        Assert.assertEquals(
                "https://weile-test.oss-cn-shenzhen.aliyuncs.com/image/2026/12/14/a.jpg", url);
    }

    @Test
    public void aliyunGetUrl_shouldUseHttpsAlways() {
        StorageProperties props = buildProps();
        AliyunOssStorage storage = new AliyunOssStorage(props);

        // 原 OssUtils.uploadArrayFile 用 http，这里统一为 https
        Assert.assertTrue(storage.getUrl("image/a.jpg").startsWith("https://"));
    }

    @Test
    public void qiniuGetUrl_shouldReturnOriginalWhenInputIsAbsoluteUrl() {
        StorageProperties props = buildProps();
        QiniuStorage storage = new QiniuStorage(props);

        String legacy = "https://old-bucket.oss-cn-shenzhen.aliyuncs.com/2022/08/abc.jpg";
        Assert.assertEquals(legacy, storage.getUrl(legacy));
    }

    @Test
    public void qiniuGetUrl_shouldJoinDomainForKey() {
        StorageProperties props = buildProps();
        QiniuStorage storage = new QiniuStorage(props);

        Assert.assertEquals("https://img.example.com/image/a.jpg",
                storage.getUrl("image/a.jpg"));
    }

    @Test
    public void storageType_shouldMatchImplementation() {
        StorageProperties props = buildProps();
        Assert.assertEquals("aliyun", new AliyunOssStorage(props).type());
        Assert.assertEquals("qiniu", new QiniuStorage(props).type());
    }

    @Test
    public void router_shouldRouteVideoToQiniuAndImageToDefault() {
        StorageProperties props = buildProps();
        AliyunOssStorage aliyun = new AliyunOssStorage(props);
        QiniuStorage qiniu = new QiniuStorage(props);
        StorageRouter router = new StorageRouter(props, aliyun, qiniu);

        Assert.assertEquals("aliyun", router.forBiz("image").type());
        Assert.assertEquals("aliyun", router.forBiz(null).type());
        Assert.assertEquals("qiniu", router.forBiz("video").type());
        Assert.assertEquals("qiniu", router.forBiz("cover").type());
        Assert.assertEquals("qiniu", router.forBiz("VIDEO").type());
    }

    @Test
    public void router_getUrl_shouldHandleLegacyUrlForBothBiz() {
        StorageProperties props = buildProps();
        StorageRouter router = new StorageRouter(props,
                new AliyunOssStorage(props), new QiniuStorage(props));

        // 完整 URL 无论 biz 都原样返回（存量数据兼容）
        String legacy = "https://old.example.com/2022/08/abc.jpg";
        Assert.assertEquals(legacy, router.getUrl(legacy));

        // 纯 key 按 biz 路由：
        // image/* → 默认实现（aliyun，见 props.type=aliyun）
        Assert.assertEquals("https://weile-test.oss-cn-shenzhen.aliyuncs.com/image/a.jpg",
                router.getUrl("image/a.jpg"));
        // video/* → 七牛（公有域名）
        Assert.assertEquals("https://img.example.com/video/a.mp4",
                router.getUrl("video/a.mp4"));
    }

    @Test
    public void aliyunGetUploadToken_shouldThrowUnsupported() {
        StorageProperties props = buildProps();
        AliyunOssStorage storage = new AliyunOssStorage(props);
        try {
            storage.getUploadToken("image/a.jpg", 3600);
            Assert.fail("阿里云直传凭证应抛 UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // 预期行为
        }
    }
}
