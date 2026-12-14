package com.cyl.manager.cms.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.cyl.manager.cms.domain.entity.ChatConversation;
import com.cyl.manager.cms.domain.entity.ChatMessage;
import com.cyl.manager.cms.mapper.ChatConversationMapper;
import com.cyl.manager.cms.mapper.ChatMessageMapper;
import com.cyl.manager.ums.domain.entity.Member;
import com.cyl.manager.ums.mapper.MemberMapper;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.exception.base.BaseException;
import com.ruoyi.system.domain.SysConfig;
import com.ruoyi.system.service.ISysConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 在线客服 Service。
 *
 * <p>消息通道：REST + 轮询（不引入 socket.io）。每条消息落库后：
 * <ul>
 *   <li>更新会话最后消息 / 未读数</li>
 *   <li>用户消息 → 推送到所有启用的外部平台 Webhook</li>
 *   <li>客服回复 / 外部平台回复 → 小程序端轮询拉取</li>
 * </ul>
 *
 * @author weile
 */
@Service
public class ChatService {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private ChatConversationMapper conversationMapper;
    @Autowired
    private ChatMessageMapper messageMapper;
    @Autowired
    private com.cyl.manager.cms.mapper.ChatPlatformMapper chatPlatformMapper;
    @Autowired
    private MemberMapper memberMapper;
    @Autowired
    private ChatWebhookNotifier webhookNotifier;
    @Autowired
    private ISysConfigService sysConfigService;

    // ==================================================================
    // 小程序端
    // ==================================================================

    /**
     * 客服配置（欢迎语 + 猜你想问），解析自 sys_config.mall.chat。
     */
    public Map<String, Object> h5Config() {
        String raw = sysConfigService.selectConfigByKey("mall.chat");
        Map<String, Object> result = new LinkedHashMap<>();
        String welcome = "您好，欢迎咨询威勒商城，请问有什么可以帮您？";
        List<Map<String, Object>> questions = new ArrayList<>();
        if (StringUtils.isNotBlank(raw)) {
            try {
                JSONObject json = JSON.parseObject(raw);
                if (json != null) {
                    if (StringUtils.isNotBlank(json.getString("welcome"))) {
                        welcome = json.getString("welcome");
                    }
                    if (json.getJSONArray("questions") != null) {
                        for (int i = 0; i < json.getJSONArray("questions").size(); i++) {
                            JSONObject q = json.getJSONArray("questions").getJSONObject(i);
                            Map<String, Object> item = new LinkedHashMap<>();
                            item.put("id", q.get("id"));
                            item.put("title", q.getString("title"));
                            questions.add(item);
                        }
                    }
                }
            } catch (Exception ignore) {
                // 配置坏 JSON 降级为默认
            }
        }
        result.put("welcome", welcome);
        result.put("questions", questions);
        return result;
    }

    /**
     * 获取或创建当前会员的进行中会话。
     */
    public ChatConversation getOrCreateConversation(Member member) {
        if (member == null || member.getId() == null) {
            throw new BaseException("请先登录");
        }
        ChatConversation conv = findByMemberId(member.getId());
        if (conv == null) {
            conv = new ChatConversation();
            conv.setMemberId(member.getId());
            conv.setMemberNickname(member.getNickname());
            conv.setMemberAvatar(member.getAvatar());
            conv.setUnreadAdmin(0);
            conv.setUnreadMember(0);
            conv.setStatus(1);
            conv.setSource("mini");
            conv.setCreateBy(member.getId());
            conv.setCreateTime(LocalDateTime.now());
            conv.setUpdateBy(member.getId());
            conv.setUpdateTime(LocalDateTime.now());
            conversationMapper.insert(conv);
            // 创建即生成欢迎语（系统消息）
            Map<String, Object> cfg = h5Config();
            String welcome = String.valueOf(cfg.get("welcome"));
            appendMessage(conv, ChatMessage.SENDER_SYSTEM, null, "威勒商城客服", null,
                    "text", welcome, null, "mini", null, false);
            return conversationMapper.selectById(conv.getId());
        }
        // 已结束的会话重新打开
        if (conv.getStatus() != null && conv.getStatus() == 0) {
            reopenConversation(conv.getId());
            conv.setStatus(1);
        }
        // 更新会员昵称头像快照
        if (!StringUtils.equals(conv.getMemberNickname(), member.getNickname())
                || !StringUtils.equals(conv.getMemberAvatar(), member.getAvatar())) {
            UpdateWrapper<ChatConversation> uw = new UpdateWrapper<>();
            uw.eq("id", conv.getId());
            uw.set("member_nickname", member.getNickname());
            uw.set("member_avatar", member.getAvatar());
            conversationMapper.update(null, uw);
            conv.setMemberNickname(member.getNickname());
            conv.setMemberAvatar(member.getAvatar());
        }
        return conv;
    }

    public ChatConversation findByMemberId(Long memberId) {
        QueryWrapper<ChatConversation> qw = new QueryWrapper<>();
        qw.eq("member_id", memberId);
        qw.orderByDesc("id");
        qw.last("LIMIT 1");
        return conversationMapper.selectOne(qw);
    }

    /**
     * 小程序端：发送消息（用户）。
     *
     * @param member 当前会员
     * @param msgType 消息类型 text/image
     * @param content 内容
     */
    @Transactional(rollbackFor = Exception.class)
    public ChatMessage h5Send(Member member, String msgType, String content) {
        if (StringUtils.isBlank(content)) {
            throw new BaseException("消息内容不能为空");
        }
        String type = StringUtils.defaultIfBlank(msgType, "text");
        if (!"text".equals(type) && !"image".equals(type)) {
            throw new BaseException("暂不支持的消息类型：" + type);
        }
        ChatConversation conv = getOrCreateConversation(member);
        // 如果会话已结束（历史会话），重新开启
        if (conv.getStatus() != null && conv.getStatus() == 0) {
            reopenConversation(conv.getId());
        }
        ChatMessage msg = appendMessage(conv, ChatMessage.SENDER_USER, member.getId(),
                member.getNickname(), member.getAvatar(), type, content, null, "mini", null, true);
        // 推送到外部平台（异步）
        webhookNotifier.pushAll("chat.message", msg.getId(), conv.getId(), buildWebhookPayload(conv, msg));
        return msg;
    }

    /**
     * 小程序端：拉取会话与消息（轮询）。
     *
     * @param member   当前会员
     * @param afterId  只返回 id > afterId 的消息（轮询用），为空则返回最近 limit 条
     * @param limit    条数上限，默认 50
     */
    public Map<String, Object> h5Poll(Member member, Long afterId, Integer limit) {
        ChatConversation conv = getOrCreateConversation(member);
        int size = limit == null || limit <= 0 || limit > 200 ? 50 : limit;
        List<ChatMessage> messages;
        QueryWrapper<ChatMessage> qw = new QueryWrapper<>();
        qw.eq("conversation_id", conv.getId());
        if (afterId != null && afterId > 0) {
            qw.gt("id", afterId);
            qw.orderByAsc("id");
        } else {
            qw.orderByDesc("id");
            qw.last("LIMIT " + size);
        }
        messages = messageMapper.selectList(qw);
        if (afterId == null || afterId <= 0) {
            Collections.reverse(messages);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("conversation", buildH5Conversation(conv));
        result.put("messages", buildH5Messages(conv, messages));
        result.put("serverTime", LocalDateTime.now().format(TIME_FMT));
        return result;
    }

    /**
     * 小程序端：标记已读（清零会员端未读）。
     */
    public void h5Read(Long memberId) {
        ChatConversation conv = findByMemberId(memberId);
        if (conv == null) {
            return;
        }
        UpdateWrapper<ChatConversation> uw = new UpdateWrapper<>();
        uw.eq("id", conv.getId());
        uw.set("unread_member", 0);
        conversationMapper.update(null, uw);
    }

    private Map<String, Object> buildH5Conversation(ChatConversation conv) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", conv.getId());
        m.put("status", conv.getStatus());
        m.put("lastMessage", conv.getLastMessage());
        m.put("lastMessageTime", conv.getLastMessageTime() == null ? null
                : conv.getLastMessageTime().format(TIME_FMT));
        m.put("unreadMember", conv.getUnreadMember() == null ? 0 : conv.getUnreadMember());
        return m;
    }

    private List<Map<String, Object>> buildH5Messages(ChatConversation conv, List<ChatMessage> messages) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (ChatMessage msg : messages) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", msg.getId());
            m.put("senderType", msg.getSenderType());
            m.put("from", senderTypeOfH5(msg.getSenderType()));
            m.put("senderName", msg.getSenderName());
            m.put("senderAvatar", msg.getSenderAvatar());
            m.put("msgType", msg.getMsgType());
            m.put("content", msg.getContent());
            m.put("extra", msg.getExtra());
            m.put("createTime", msg.getCreateTime() == null ? null : msg.getCreateTime().format(TIME_FMT));
            list.add(m);
        }
        return list;
    }

    /**
     * 小程序端展示口径：customer=本人 / customer_service=客服 / system=系统 / platform=外部平台客服。
     */
    private String senderTypeOfH5(Integer senderType) {
        int t = senderType == null ? 0 : senderType;
        switch (t) {
            case ChatMessage.SENDER_USER:
                return "customer";
            case ChatMessage.SENDER_ADMIN:
            case ChatMessage.SENDER_PLATFORM:
                return "customer_service";
            case ChatMessage.SENDER_SYSTEM:
            default:
                return "system";
        }
    }

    // ==================================================================
    // 管理端
    // ==================================================================

    /**
     * 管理端：会话分页（按最后消息时间倒序）。
     */
    public Map<String, Object> adminConversationPage(Integer status, String keyword,
                                                     org.springframework.data.domain.Pageable page) {
        if (page != null) {
            PageHelper.startPage(page.getPageNumber() + 1, page.getPageSize());
        }
        QueryWrapper<ChatConversation> qw = new QueryWrapper<>();
        if (status != null) {
            qw.eq("status", status);
        }
        if (StringUtils.isNotBlank(keyword)) {
            String kw = keyword.trim();
            qw.and(w -> w.like("member_nickname", kw).or().like("last_message", kw)
                    .or().eq("member_id", kw.matches("\\d+") ? Long.valueOf(kw) : -1L));
        }
        qw.orderByDesc("last_message_time", "id");
        List<ChatConversation> list = conversationMapper.selectList(qw);
        long total = list instanceof com.github.pagehelper.Page
                ? ((com.github.pagehelper.Page<?>) list).getTotal() : list.size();
        List<Map<String, Object>> rows = new ArrayList<>();
        for (ChatConversation conv : list) {
            rows.add(buildAdminConversation(conv));
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("content", rows);
        result.put("totalElements", total);
        result.put("totalPages", page == null || page.getPageSize() <= 0
                ? 1 : (int) Math.ceil((double) total / page.getPageSize()));
        result.put("number", page == null ? 0 : page.getPageNumber());
        result.put("size", page == null ? 10 : page.getPageSize());
        return result;
    }

    /**
     * 管理端：会话详情（含消息列表）。
     *
     * @param conversationId 会话id
     * @param afterId        只拉 id > afterId 的消息（轮询用），为空则返回最近 200 条
     */
    public Map<String, Object> adminConversationDetail(Long conversationId, Long afterId) {
        ChatConversation conv = conversationMapper.selectById(conversationId);
        if (conv == null) {
            throw new BaseException("会话不存在");
        }
        QueryWrapper<ChatMessage> qw = new QueryWrapper<>();
        qw.eq("conversation_id", conversationId);
        if (afterId != null && afterId > 0) {
            qw.gt("id", afterId);
            qw.orderByAsc("id");
        } else {
            qw.orderByDesc("id");
            qw.last("LIMIT 200");
        }
        List<ChatMessage> messages = messageMapper.selectList(qw);
        if (afterId == null || afterId <= 0) {
            Collections.reverse(messages);
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("conversation", buildAdminConversation(conv));
        result.put("messages", buildAdminMessages(messages));
        result.put("serverTime", LocalDateTime.now().format(TIME_FMT));
        return result;
    }

    /**
     * 管理端：客服回复文字/图片。
     */
    @Transactional(rollbackFor = Exception.class)
    public ChatMessage adminReply(Long conversationId, Long adminId, String adminName,
                                  String msgType, String content) {
        if (StringUtils.isBlank(content)) {
            throw new BaseException("回复内容不能为空");
        }
        ChatConversation conv = conversationMapper.selectById(conversationId);
        if (conv == null) {
            throw new BaseException("会话不存在");
        }
        if (conv.getStatus() != null && conv.getStatus() == 0) {
            reopenConversation(conv.getId());
        }
        String type = StringUtils.defaultIfBlank(msgType, "text");
        ChatMessage msg = appendMessage(conv, ChatMessage.SENDER_ADMIN, adminId,
                StringUtils.defaultIfBlank(adminName, "客服"), null, type, content, null, "admin", null, false);
        // 客服回复也推送到外部平台，便于其他平台同步看到
        webhookNotifier.pushAll("chat.message", msg.getId(), conv.getId(), buildWebhookPayload(conv, msg));
        return msg;
    }

    /**
     * 管理端：标记会话已读（清零管理端未读）。
     */
    public void adminRead(Long conversationId) {
        UpdateWrapper<ChatConversation> uw = new UpdateWrapper<>();
        uw.eq("id", conversationId);
        uw.set("unread_admin", 0);
        conversationMapper.update(null, uw);
    }

    /**
     * 管理端：结束会话。
     */
    @Transactional(rollbackFor = Exception.class)
    public int adminClose(Long conversationId) {
        ChatConversation conv = conversationMapper.selectById(conversationId);
        if (conv == null) {
            throw new BaseException("会话不存在");
        }
        UpdateWrapper<ChatConversation> uw = new UpdateWrapper<>();
        uw.eq("id", conversationId);
        uw.set("status", 0);
        uw.set("update_time", LocalDateTime.now());
        int n = conversationMapper.update(null, uw);
        ChatMessage systemMsg = appendMessage(conv, ChatMessage.SENDER_SYSTEM, null, "系统", null,
                "text", "客服服务已结束，感谢您的咨询。", null, "admin", null, false);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("conversationId", conversationId);
        payload.put("memberId", conv.getMemberId());
        payload.put("memberNickname", conv.getMemberNickname());
        payload.put("messageId", systemMsg.getId());
        payload.put("createTime", LocalDateTime.now().format(TIME_FMT));
        webhookNotifier.pushAll("chat.conversation.close", systemMsg.getId(), conversationId, payload);
        return n;
    }

    /**
     * 管理端：删除会话及其消息。
     */
    @Transactional(rollbackFor = Exception.class)
    public int adminDelete(Long conversationId) {
        QueryWrapper<ChatMessage> qw = new QueryWrapper<>();
        qw.eq("conversation_id", conversationId);
        messageMapper.delete(qw);
        return conversationMapper.deleteById(conversationId);
    }

    // ==================================================================
    // 外部平台入站回推
    // ==================================================================

    /**
     * 外部平台通过回调把消息回推给小程序用户。
     *
     * @param token      平台 callback_token（校验）
     * @param memberId   目标会员id（必填）
     * @param msgType    text/image，默认 text
     * @param content    内容
     * @param senderName 平台侧发送人名称，可空
     * @param platformMsgId 平台消息id，可空
     */
    @Transactional(rollbackFor = Exception.class)
    public ChatMessage platformCallback(String token, Long memberId, String msgType,
                                        String content, String senderName, String platformMsgId) {
        if (StringUtils.isBlank(token)) {
            throw new BaseException("缺少回调 token");
        }
        ChatConversation conv = null;
        if (memberId != null) {
            conv = findByMemberId(memberId);
        }
        if (conv == null) {
            throw new BaseException("会员不存在或没有会话记录");
        }
        if (StringUtils.isBlank(content)) {
            throw new BaseException("消息内容不能为空");
        }
        String type = StringUtils.defaultIfBlank(msgType, "text");
        if (!"text".equals(type) && !"image".equals(type)) {
            throw new BaseException("暂不支持的消息类型：" + type);
        }
        ChatMessage msg = appendMessage(conv, ChatMessage.SENDER_PLATFORM, null,
                StringUtils.defaultIfBlank(senderName, "外部平台客服"), null,
                type, content, null, "webhook", platformMsgId, false);
        return msg;
    }

    /**
     * 校验平台回调 token 是否有效（存在启用的平台配置且 token 匹配）。
     */
    public boolean validCallbackToken(String token) {
        if (StringUtils.isBlank(token)) {
            return false;
        }
        QueryWrapper<com.cyl.manager.cms.domain.entity.ChatPlatform> qw = new QueryWrapper<>();
        qw.eq("callback_token", token);
        qw.eq("enabled", 1);
        return chatPlatformMapper.selectCount(qw) > 0;
    }

    // ==================================================================
    // 内部工具
    // ==================================================================

    /**
     * 追加一条消息并更新会话统计。
     *
     * @param increaseUnreadAdmin 是否增加管理端未读（用户消息）
     */
    private ChatMessage appendMessage(ChatConversation conv, int senderType, Long senderId, String senderName,
                                      String senderAvatar, String msgType, String content, String extra,
                                      String source, String platformMsgId, boolean increaseUnreadAdmin) {
        ChatMessage msg = new ChatMessage();
        msg.setConversationId(conv.getId());
        msg.setMemberId(conv.getMemberId());
        msg.setSenderType(senderType);
        msg.setSenderId(senderId);
        msg.setSenderName(senderName);
        msg.setSenderAvatar(senderAvatar);
        msg.setMsgType(msgType);
        msg.setContent(content);
        msg.setExtra(extra);
        msg.setSource(source);
        msg.setPlatformMsgId(platformMsgId);
        msg.setCreateTime(LocalDateTime.now());
        messageMapper.insert(msg);

        String preview = preview(msgType, content);
        UpdateWrapper<ChatConversation> uw = new UpdateWrapper<>();
        uw.eq("id", conv.getId());
        uw.set("last_message", preview);
        uw.set("last_message_time", msg.getCreateTime());
        uw.set("last_sender_type", senderType);
        uw.set("update_time", msg.getCreateTime());
        if (senderType == ChatMessage.SENDER_USER) {
            uw.setSql("unread_admin = IFNULL(unread_admin, 0) + " + (increaseUnreadAdmin ? 1 : 0));
        } else if (senderType != ChatMessage.SENDER_SYSTEM) {
            uw.setSql("unread_member = IFNULL(unread_member, 0) + 1");
        }
        conversationMapper.update(null, uw);
        // 同步内存对象快照，供推送载荷使用
        conv.setLastMessage(preview);
        conv.setLastMessageTime(msg.getCreateTime());
        conv.setLastSenderType(senderType);
        return msg;
    }

    private void reopenConversation(Long conversationId) {
        UpdateWrapper<ChatConversation> uw = new UpdateWrapper<>();
        uw.eq("id", conversationId);
        uw.set("status", 1);
        uw.set("update_time", LocalDateTime.now());
        conversationMapper.update(null, uw);
    }

    private String preview(String msgType, String content) {
        String c = StringUtils.defaultString(content);
        if ("image".equals(msgType)) {
            return "[图片]";
        }
        return c.length() > 120 ? c.substring(0, 120) : c;
    }

    private Map<String, Object> buildAdminConversation(ChatConversation conv) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", conv.getId());
        m.put("memberId", conv.getMemberId());
        m.put("memberNickname", conv.getMemberNickname());
        m.put("memberAvatar", conv.getMemberAvatar());
        m.put("lastMessage", conv.getLastMessage());
        m.put("lastMessageTime", conv.getLastMessageTime() == null ? null
                : conv.getLastMessageTime().format(TIME_FMT));
        m.put("lastSenderType", conv.getLastSenderType());
        m.put("unreadAdmin", conv.getUnreadAdmin() == null ? 0 : conv.getUnreadAdmin());
        m.put("unreadMember", conv.getUnreadMember() == null ? 0 : conv.getUnreadMember());
        m.put("status", conv.getStatus());
        m.put("source", conv.getSource());
        m.put("createTime", conv.getCreateTime() == null ? null : conv.getCreateTime().format(TIME_FMT));
        return m;
    }

    private List<Map<String, Object>> buildAdminMessages(List<ChatMessage> messages) {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (ChatMessage msg : messages) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", msg.getId());
            m.put("conversationId", msg.getConversationId());
            m.put("memberId", msg.getMemberId());
            m.put("senderType", msg.getSenderType());
            m.put("senderName", msg.getSenderName());
            m.put("senderAvatar", msg.getSenderAvatar());
            m.put("msgType", msg.getMsgType());
            m.put("content", msg.getContent());
            m.put("extra", msg.getExtra());
            m.put("source", msg.getSource());
            m.put("platformMsgId", msg.getPlatformMsgId());
            m.put("createTime", msg.getCreateTime() == null ? null : msg.getCreateTime().format(TIME_FMT));
            rows.add(m);
        }
        return rows;
    }

    private Map<String, Object> buildWebhookPayload(ChatConversation conv, ChatMessage msg) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("conversationId", conv.getId());
        payload.put("messageId", msg.getId());
        payload.put("memberId", conv.getMemberId());
        payload.put("memberNickname", conv.getMemberNickname());
        payload.put("senderType", msg.getSenderType());
        payload.put("senderName", msg.getSenderName());
        payload.put("msgType", msg.getMsgType());
        payload.put("content", msg.getContent());
        payload.put("createTime", msg.getCreateTime() == null ? null : msg.getCreateTime().format(TIME_FMT));
        return payload;
    }
}
