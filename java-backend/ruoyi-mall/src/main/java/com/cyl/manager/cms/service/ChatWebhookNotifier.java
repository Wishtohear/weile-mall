package com.cyl.manager.cms.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.cyl.manager.cms.domain.entity.ChatDeliveryLog;
import com.cyl.manager.cms.domain.entity.ChatPlatform;
import com.cyl.manager.cms.mapper.ChatDeliveryLogMapper;
import com.cyl.manager.cms.mapper.ChatPlatformMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import javax.annotation.PreDestroy;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 客服消息外部平台推送器。
 *
 * <p>支持三种格式：
 * <ul>
 *   <li>{@code generic}：通用 Webhook，POST 原始事件 JSON（可配自定义请求头）</li>
 *   <li>{@code wecom}：企业微信群机器人 text 消息格式</li>
 *   <li>{@code feishu}：飞书群机器人 text 消息格式</li>
 * </ul>
 * 推送为异步执行，每次推送结果写入 {@code cms_chat_delivery_log}。
 *
 * @author weile
 */
@Slf4j
@Component
public class ChatWebhookNotifier {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private ChatPlatformMapper chatPlatformMapper;
    @Autowired
    private ChatDeliveryLogMapper chatDeliveryLogMapper;
    @Autowired
    private RestTemplate restTemplate;

    /** 推送线程池（守护线程，不阻塞业务接口） */
    private final ExecutorService executor = Executors.newFixedThreadPool(4, r -> {
        Thread t = new Thread(r, "chat-webhook");
        t.setDaemon(true);
        return t;
    });

    @PreDestroy
    public void shutdown() {
        executor.shutdownNow();
    }

    /**
     * 向所有启用的外部平台异步推送事件。
     *
     * @param event       事件名，如 chat.message / chat.conversation.close
     * @param messageId   关联消息id，可空
     * @param conversationId 会话id，可空
     * @param payload     事件数据（会原样放进 generic JSON，也会被格式化为 wecom/feishu 文本）
     */
    public void pushAll(String event, Long messageId, Long conversationId, Map<String, Object> payload) {
        List<ChatPlatform> platforms;
        try {
            platforms = chatPlatformMapper.selectList(
                    new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ChatPlatform>()
                            .eq("enabled", 1));
        } catch (Exception e) {
            log.warn("[chat][webhook] 读取外部平台配置失败: {}", e.getMessage());
            return;
        }
        if (platforms == null || platforms.isEmpty()) {
            return;
        }
        for (ChatPlatform platform : platforms) {
            executor.submit(() -> pushOne(platform, event, messageId, conversationId, payload));
        }
    }

    /**
     * 同步推送测试消息（管理端"测试推送"按钮使用）。
     */
    public ChatDeliveryLog pushTest(ChatPlatform platform) {
        Map<String, Object> payload = new java.util.LinkedHashMap<>();
        payload.put("event", "test");
        payload.put("title", "威勒商城客服");
        payload.put("content", "这是一条来自威勒商城客服的外部平台测试消息，如收到说明配置成功。");
        payload.put("time", LocalDateTime.now().format(TIME_FMT));
        return pushOne(platform, "test", null, null, payload);
    }

    /**
     * 同步推送单个平台，返回写入的推送日志。
     */
    public ChatDeliveryLog pushOne(ChatPlatform platform, String event, Long messageId,
                                   Long conversationId, Map<String, Object> payload) {
        ChatDeliveryLog logRow = new ChatDeliveryLog();
        logRow.setMessageId(messageId);
        logRow.setConversationId(conversationId);
        logRow.setPlatformId(platform.getId());
        logRow.setEvent(event);
        logRow.setCreateTime(LocalDateTime.now());
        String body = buildBody(platform, event, payload);
        logRow.setRequestBody(body);
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (StringUtils.isNotBlank(platform.getHeaders())) {
                JSONObject custom = JSON.parseObject(platform.getHeaders());
                if (custom != null) {
                    for (String key : custom.keySet()) {
                        headers.set(key, String.valueOf(custom.get(key)));
                    }
                }
            }
            HttpEntity<String> entity = new HttpEntity<>(body, headers);
            ResponseEntity<String> resp = restTemplate.postForEntity(platform.getWebhookUrl(), entity, String.class);
            logRow.setHttpStatus(resp.getStatusCodeValue());
            logRow.setResponseBody(resp.getBody());
            // 企业微信/飞书业务失败也在 200 的 body 里
            boolean ok = resp.getStatusCode().is2xxSuccessful();
            if (ok && StringUtils.isNotBlank(resp.getBody())) {
                try {
                    JSONObject json = JSON.parseObject(resp.getBody());
                    if (json != null) {
                        Integer errcode = json.getInteger("errcode");
                        Integer code = json.getInteger("code");
                        if ((errcode != null && errcode != 0) || (code != null && code != 0)) {
                            ok = false;
                            logRow.setError(json.getString("errmsg") != null
                                    ? json.getString("errmsg") : json.getString("msg"));
                        }
                    }
                } catch (Exception ignore) {
                    // 非 JSON 响应按 HTTP 状态判断
                }
            }
            logRow.setSuccess(ok ? 1 : 0);
            if (!ok && StringUtils.isBlank(logRow.getError())) {
                logRow.setError("外部平台返回失败状态");
            }
        } catch (Exception e) {
            logRow.setSuccess(0);
            logRow.setError(StringUtils.defaultIfBlank(e.getMessage(), e.getClass().getSimpleName()));
            log.warn("[chat][webhook] 推送失败 platform={}({}) event={}: {}",
                    platform.getName(), platform.getId(), event, e.getMessage());
        }
        try {
            chatDeliveryLogMapper.insert(logRow);
        } catch (Exception e) {
            log.warn("[chat][webhook] 写推送日志失败: {}", e.getMessage());
        }
        return logRow;
    }

    private String buildBody(ChatPlatform platform, String event, Map<String, Object> payload) {
        String type = StringUtils.defaultString(platform.getPlatformType(), ChatPlatform.TYPE_GENERIC).toLowerCase();
        String text = buildText(event, payload);
        if (ChatPlatform.TYPE_WECOM.equals(type)) {
            JSONObject body = new JSONObject();
            body.put("msgtype", "text");
            JSONObject textObj = new JSONObject();
            textObj.put("content", text);
            body.put("text", textObj);
            return body.toJSONString();
        }
        if (ChatPlatform.TYPE_FEISHU.equals(type)) {
            JSONObject body = new JSONObject();
            body.put("msg_type", "text");
            JSONObject content = new JSONObject();
            content.put("text", text);
            body.put("content", content);
            return body.toJSONString();
        }
        // generic：原样推事件 JSON，另附可读文本
        JSONObject body = new JSONObject(true);
        body.put("event", event);
        body.put("text", text);
        if (payload != null) {
            body.putAll(payload);
        }
        return body.toJSONString();
    }

    @SuppressWarnings("unchecked")
    private String buildText(String event, Map<String, Object> payload) {
        if (payload == null) {
            return "【威勒商城客服】" + StringUtils.defaultString(event);
        }
        if ("test".equals(event)) {
            return "【威勒商城客服】" + StringUtils.defaultString((String) payload.get("content"));
        }
        StringBuilder sb = new StringBuilder();
        sb.append("【威勒商城客服】");
        Object memberId = payload.get("memberId");
        Object memberNickname = payload.get("memberNickname");
        Object senderType = payload.get("senderType");
        Object senderName = payload.get("senderName");
        Object msgType = payload.get("msgType");
        Object content = payload.get("content");
        Object time = payload.get("createTime");
        if ("chat.conversation.close".equals(event)) {
            sb.append("会话已结束 会员#").append(memberId).append(" ")
                    .append(StringUtils.defaultString(String.valueOf(memberNickname)));
            return sb.toString();
        }
        sb.append("\n会员：").append(memberId == null ? "-" : ("#" + memberId))
                .append(" ").append(StringUtils.defaultString(String.valueOf(memberNickname)));
        sb.append("\n发送方：").append(senderTypeText(senderType))
                .append(StringUtils.isNotBlank(String.valueOf(senderName)) ? "（" + senderName + "）" : "");
        if ("image".equals(String.valueOf(msgType))) {
            sb.append("\n图片：").append(StringUtils.defaultString(String.valueOf(content)));
        } else if ("goods".equals(String.valueOf(msgType))) {
            sb.append("\n商品卡片：").append(StringUtils.defaultString(String.valueOf(content)));
        } else if ("order".equals(String.valueOf(msgType))) {
            sb.append("\n订单卡片：").append(StringUtils.defaultString(String.valueOf(content)));
        } else {
            sb.append("\n内容：").append(StringUtils.defaultString(String.valueOf(content)));
        }
        if (time != null) {
            sb.append("\n时间：").append(String.valueOf(time));
        }
        return sb.toString();
    }

    private String senderTypeText(Object senderType) {
        int t = senderType == null ? 0 : Integer.parseInt(String.valueOf(senderType));
        switch (t) {
            case 1:
                return "用户";
            case 2:
                return "客服";
            case 3:
                return "系统";
            case 4:
                return "外部平台";
            default:
                return "未知";
        }
    }
}
