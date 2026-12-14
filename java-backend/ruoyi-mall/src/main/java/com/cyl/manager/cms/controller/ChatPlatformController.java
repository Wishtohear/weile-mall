package com.cyl.manager.cms.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cyl.manager.cms.domain.entity.ChatDeliveryLog;
import com.cyl.manager.cms.domain.entity.ChatPlatform;
import com.cyl.manager.cms.mapper.ChatDeliveryLogMapper;
import com.cyl.manager.cms.mapper.ChatPlatformMapper;
import com.cyl.manager.cms.service.ChatWebhookNotifier;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.exception.base.BaseException;
import com.ruoyi.common.utils.SecurityUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 客服外部平台对接 Controller（管理端）
 *
 * @author weile
 */
@RestController
@RequestMapping("/cms/chatPlatform")
public class ChatPlatformController extends BaseController {

    @Autowired
    private ChatPlatformMapper chatPlatformMapper;
    @Autowired
    private ChatDeliveryLogMapper chatDeliveryLogMapper;
    @Autowired
    private ChatWebhookNotifier chatWebhookNotifier;

    @PreAuthorize("@ss.hasPermi('cms:chatPlatform:list')")
    @PostMapping("/list")
    public ResponseEntity<PageImpl<ChatPlatform>> list(@RequestBody(required = false) ChatPlatform query,
                                                       Pageable page) {
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        QueryWrapper<ChatPlatform> qw = new QueryWrapper<>();
        if (query != null && StringUtils.isNotBlank(query.getName())) {
            qw.like("name", query.getName());
        }
        if (query != null && query.getEnabled() != null) {
            qw.eq("enabled", query.getEnabled());
        }
        qw.orderByDesc("id");
        List<ChatPlatform> list = chatPlatformMapper.selectList(qw);
        long total = list instanceof com.github.pagehelper.Page
                ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size();
        return ResponseEntity.ok(new PageImpl<>(list, page, total));
    }

    @PreAuthorize("@ss.hasPermi('cms:chatPlatform:query')")
    @GetMapping("/{id}")
    public ResponseEntity<ChatPlatform> getInfo(@PathVariable Long id) {
        return ResponseEntity.ok(chatPlatformMapper.selectById(id));
    }

    @PreAuthorize("@ss.hasPermi('cms:chatPlatform:add')")
    @Log(title = "客服外部平台", businessType = BusinessType.INSERT)
    @PostMapping
    public ResponseEntity<Integer> add(@RequestBody ChatPlatform platform) {
        validate(platform, null);
        platform.setCreateBy(SecurityUtils.getUserId());
        platform.setCreateTime(LocalDateTime.now());
        if (platform.getEnabled() == null) {
            platform.setEnabled(1);
        }
        if (StringUtils.isBlank(platform.getPlatformType())) {
            platform.setPlatformType(ChatPlatform.TYPE_GENERIC);
        }
        return ResponseEntity.ok(chatPlatformMapper.insert(platform));
    }

    @PreAuthorize("@ss.hasPermi('cms:chatPlatform:edit')")
    @Log(title = "客服外部平台", businessType = BusinessType.UPDATE)
    @PutMapping
    public ResponseEntity<Integer> edit(@RequestBody ChatPlatform platform) {
        if (platform.getId() == null) {
            throw new BaseException("修改平台配置必须指定 id");
        }
        validate(platform, platform.getId());
        platform.setUpdateBy(SecurityUtils.getUserId());
        platform.setUpdateTime(LocalDateTime.now());
        return ResponseEntity.ok(chatPlatformMapper.updateById(platform));
    }

    @PreAuthorize("@ss.hasPermi('cms:chatPlatform:remove')")
    @Log(title = "客服外部平台", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public ResponseEntity<Integer> remove(@PathVariable Long id) {
        return ResponseEntity.ok(chatPlatformMapper.deleteById(id));
    }

    /**
     * 测试推送（同步返回日志结果）。
     */
    @PreAuthorize("@ss.hasPermi('cms:chatPlatform:test')")
    @PostMapping("/test/{id}")
    public AjaxResult test(@PathVariable Long id) {
        ChatPlatform platform = chatPlatformMapper.selectById(id);
        if (platform == null) {
            throw new BaseException("平台配置不存在");
        }
        ChatDeliveryLog log = chatWebhookNotifier.pushTest(platform);
        return AjaxResult.successData(log);
    }

    /**
     * 推送日志分页。
     */
    @PreAuthorize("@ss.hasPermi('cms:chatPlatform:log')")
    @PostMapping("/log/list")
    public ResponseEntity<PageImpl<ChatDeliveryLog>> logList(@RequestBody(required = false) ChatDeliveryLog query,
                                                             Pageable page) {
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        QueryWrapper<ChatDeliveryLog> qw = new QueryWrapper<>();
        if (query != null && query.getPlatformId() != null) {
            qw.eq("platform_id", query.getPlatformId());
        }
        if (query != null && query.getSuccess() != null) {
            qw.eq("success", query.getSuccess());
        }
        if (query != null && StringUtils.isNotBlank(query.getEvent())) {
            qw.eq("event", query.getEvent());
        }
        qw.orderByDesc("id");
        List<ChatDeliveryLog> list = chatDeliveryLogMapper.selectList(qw);
        long total = list instanceof com.github.pagehelper.Page
                ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size();
        return ResponseEntity.ok(new PageImpl<>(list, page, total));
    }

    private void validate(ChatPlatform platform, Long id) {
        if (platform == null || StringUtils.isBlank(platform.getName())) {
            throw new BaseException("平台名称不能为空");
        }
        if (StringUtils.isBlank(platform.getWebhookUrl())) {
            throw new BaseException("Webhook 地址不能为空");
        }
        if (!platform.getWebhookUrl().startsWith("http://") && !platform.getWebhookUrl().startsWith("https://")) {
            throw new BaseException("Webhook 地址必须以 http:// 或 https:// 开头");
        }
        if (StringUtils.isNotBlank(platform.getHeaders())) {
            try {
                com.alibaba.fastjson.JSON.parseObject(platform.getHeaders());
            } catch (Exception e) {
                throw new BaseException("自定义请求头必须是合法 JSON 对象");
            }
        }
        String type = StringUtils.defaultString(platform.getPlatformType(), ChatPlatform.TYPE_GENERIC).toLowerCase();
        if (!ChatPlatform.TYPE_GENERIC.equals(type)
                && !ChatPlatform.TYPE_WECOM.equals(type)
                && !ChatPlatform.TYPE_FEISHU.equals(type)) {
            throw new BaseException("平台类型只能是 generic / wecom / feishu");
        }
        platform.setPlatformType(type);
        if (StringUtils.isNotBlank(platform.getCallbackToken())) {
            QueryWrapper<ChatPlatform> qw = new QueryWrapper<>();
            qw.eq("callback_token", platform.getCallbackToken());
            if (id != null) {
                qw.ne("id", id);
            }
            if (chatPlatformMapper.selectCount(qw) > 0) {
                throw new BaseException("回调 token 已被其他平台占用，请更换");
            }
        }
    }
}
