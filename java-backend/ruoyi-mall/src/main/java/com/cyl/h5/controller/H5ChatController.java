package com.cyl.h5.controller;

import com.cyl.h5.config.SecurityUtil;
import com.cyl.manager.cms.domain.entity.ChatMessage;
import com.cyl.manager.cms.service.ChatService;
import com.cyl.manager.ums.domain.entity.Member;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.exception.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 在线客服 Controller（小程序 / H5）。
 *
 * <p>消息通道：REST + 轮询。小程序端接口：
 * <ul>
 *   <li>GET  /h5/chat/config —— 欢迎语 + 猜你想问</li>
 *   <li>GET  /h5/chat/poll?afterId=&limit= —— 拉取会话与增量消息</li>
 *   <li>POST /h5/chat/send —— 发送消息 {msgType, content}</li>
 *   <li>POST /h5/chat/read —— 标记已读</li>
 * </ul>
 * 外部平台入站回推：
 * <ul>
 *   <li>POST /no-auth/chat/platform/callback —— 外部平台回消息给小程序用户</li>
 * </ul>
 *
 * @author weile
 */
@RestController
@RequestMapping
public class H5ChatController {

    @Autowired
    private ChatService chatService;

    /**
     * 客服配置（免登录也可读，页面进入即可展示欢迎语/猜你想问）。
     */
    @GetMapping("/no-auth/chat/config")
    public AjaxResult config() {
        return AjaxResult.successData(chatService.h5Config());
    }

    /**
     * 小程序端：拉取会话与消息（需登录）。
     */
    @GetMapping("/h5/chat/poll")
    public AjaxResult poll(@RequestParam(required = false) Long afterId,
                           @RequestParam(required = false) Integer limit) {
        Member member = requiredMember();
        return AjaxResult.successData(chatService.h5Poll(member, afterId, limit));
    }

    /**
     * 小程序端：发送消息（需登录）。
     */
    @PostMapping("/h5/chat/send")
    public AjaxResult send(@RequestBody Map<String, Object> body) {
        Member member = requiredMember();
        String msgType = body.get("msgType") == null ? "text" : String.valueOf(body.get("msgType"));
        String content = body.get("content") == null ? null : String.valueOf(body.get("content"));
        ChatMessage msg = chatService.h5Send(member, msgType, content);
        return AjaxResult.successData(buildMessageView(msg));
    }

    /**
     * 小程序端：标记已读（需登录）。
     */
    @PostMapping("/h5/chat/read")
    public AjaxResult read() {
        Member member = requiredMember();
        chatService.h5Read(member.getId());
        return AjaxResult.success();
    }

    /**
     * 外部平台入站回推：把外部平台的消息回写给指定会员。
     *
     * <p>请求体：{token, memberId, msgType(text/image), content, senderName?, platformMsgId?}
     */
    @PostMapping("/no-auth/chat/platform/callback")
    public AjaxResult platformCallback(@RequestBody Map<String, Object> body) {
        String token = body.get("token") == null ? null : String.valueOf(body.get("token"));
        if (!chatService.validCallbackToken(token)) {
            return AjaxResult.error(401, "回调 token 无效或平台已停用");
        }
        Long memberId = null;
        if (body.get("memberId") != null) {
            try {
                memberId = Long.valueOf(String.valueOf(body.get("memberId")));
            } catch (NumberFormatException e) {
                return AjaxResult.error("memberId 格式不正确");
            }
        }
        String msgType = body.get("msgType") == null ? "text" : String.valueOf(body.get("msgType"));
        String content = body.get("content") == null ? null : String.valueOf(body.get("content"));
        String senderName = body.get("senderName") == null ? null : String.valueOf(body.get("senderName"));
        String platformMsgId = body.get("platformMsgId") == null ? null : String.valueOf(body.get("platformMsgId"));
        ChatMessage msg = chatService.platformCallback(token, memberId, msgType, content, senderName, platformMsgId);
        return AjaxResult.successData(buildMessageView(msg));
    }

    private Map<String, Object> buildMessageView(ChatMessage msg) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", msg.getId());
        m.put("conversationId", msg.getConversationId());
        m.put("senderType", msg.getSenderType());
        m.put("msgType", msg.getMsgType());
        m.put("content", msg.getContent());
        m.put("createTime", msg.getCreateTime() == null ? null
                : msg.getCreateTime().toString().replace('T', ' '));
        return m;
    }

    private Member requiredMember() {
        Member member = SecurityUtil.getLocalMember();
        if (member == null || member.getId() == null) {
            throw new ServiceException("请先登录", 401);
        }
        return member;
    }
}
