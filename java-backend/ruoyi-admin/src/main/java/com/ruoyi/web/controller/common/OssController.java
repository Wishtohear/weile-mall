package com.ruoyi.web.controller.common;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.storage.StorageRouter;
import org.springframework.beans.factory.annotation.Autowired;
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
