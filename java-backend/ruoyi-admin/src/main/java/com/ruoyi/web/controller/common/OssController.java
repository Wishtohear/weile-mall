package com.ruoyi.web.controller.common;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.storage.StorageKeyUtils;
import com.ruoyi.common.storage.StorageProperties;
import com.ruoyi.common.storage.StorageRouter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * 管理端对象存储上传入口。
 *
 * <p>改造说明（docs/10 S1-4）：
 * <ul>
 *   <li>内部改为 {@link StorageRouter}，通过配置切换 aliyun / qiniu</li>
 *   <li><b>接口路径与返回结构保持不变</b>：{@code {fileName, url}}，
 *       因为 vue-admin 的 OssImageUpload 组件依赖这两个键</li>
 *   <li>{@code url} 仍是完整可访问地址，前端零改动</li>
 * </ul>
 */
@RestController
@RequestMapping("/oss")
public class OssController {

    @Autowired
    private StorageRouter storageRouter;

    @Autowired
    private StorageProperties storageProperties;

    @PostMapping("upload")
    public AjaxResult uploadFile(MultipartFile file) {
        // 返回完整 url，保持与原实现一致
        String key = storageRouter.upload(file, "image", file.getContentType());
        String url = storageRouter.getUrl(key);
        AjaxResult ajax = AjaxResult.success();
        ajax.put("fileName", file.getOriginalFilename());
        ajax.put("url", url);
        // 附带 key，便于新前端按 key 存库（旧前端忽略即可）
        ajax.put("key", key);
        return ajax;
    }

    /**
     * 管理端视频上传（docs/20 §6.3 收尾）。
     *
     * <p>管理端不再借用小程序会员接口 {@code /h5/file/uploadVideo}：
     * 该接口已收紧为「会员登录 + 白名单 + 大小上限」，管理端 Bearer token 无法通过会员校验。
     *
     * <p>校验与小程序侧一致（同一份 {@link StorageProperties}）：扩展名白名单 + 单文件大小上限。
     * 返回结构与 {@code /oss/upload} 同风格（顶层 fileName/url/key），并附 size 便于前端展示。
     */
    @PreAuthorize("@ss.hasPermi('system:oss:upload')")
    @PostMapping("uploadVideo")
    public AjaxResult uploadVideo(MultipartFile file) {
        String ext = StorageKeyUtils.extOf(file.getOriginalFilename());
        if (!StorageKeyUtils.extAllowed(ext, storageProperties.getAllowedVideoExt())) {
            return AjaxResult.error("不支持的视频格式：" + ext + "，仅支持 "
                    + storageProperties.getAllowedVideoExt());
        }
        long maxBytes = (long) storageProperties.getMaxVideoSizeMb() * 1024 * 1024;
        if (file.getSize() > maxBytes) {
            return AjaxResult.error("视频超过大小限制：" + storageProperties.getMaxVideoSizeMb() + "MB");
        }
        String key = storageRouter.upload(file, "video", file.getContentType());
        AjaxResult ajax = AjaxResult.success();
        ajax.put("fileName", file.getOriginalFilename());
        ajax.put("url", storageRouter.getUrl(key));
        ajax.put("key", key);
        ajax.put("size", file.getSize());
        return ajax;
    }

    @PostMapping("uploadArrayFile")
    public List<String> uploadArrayFile(MultipartFile[] files) {
        List<String> urls = new ArrayList<>();
        if (files == null) {
            return urls;
        }
        for (MultipartFile file : files) {
            String key = storageRouter.upload(file, "image", file.getContentType());
            urls.add(storageRouter.getUrl(key));
        }
        return urls;
    }

    @PostMapping("deleteFile")
    public boolean deleteFile(@RequestBody String fileUrl) {
        // 兼容入参为完整 URL 或纯 key
        storageRouter.delete(fileUrl);
        return true;
    }
}
