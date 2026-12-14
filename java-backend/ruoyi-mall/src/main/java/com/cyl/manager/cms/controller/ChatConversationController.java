package com.cyl.manager.cms.controller;

import com.cyl.manager.cms.domain.entity.ChatMessage;
import com.cyl.manager.cms.service.ChatService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 在线客服会话 Controller（管理端）
 *
 * @author weile
 */
@RestController
@RequestMapping("/cms/chat")
public class ChatConversationController extends BaseController {

    @Autowired
    private ChatService chatService;

    @PreAuthorize("@ss.hasPermi('cms:chat:list')")
    @PostMapping("/conversation/list")
    public ResponseEntity<Map<String, Object>> list(@RequestBody(required = false) Map<String, Object> body,
                                                    Pageable page) {
        Integer status = null;
        String keyword = null;
        if (body != null) {
            if (body.get("status") != null && !"".equals(String.valueOf(body.get("status")))) {
                status = Integer.valueOf(String.valueOf(body.get("status")));
            }
            if (body.get("keyword") != null) {
                keyword = String.valueOf(body.get("keyword"));
            }
        }
        return ResponseEntity.ok(chatService.adminConversationPage(status, keyword, page));
    }

    @PreAuthorize("@ss.hasPermi('cms:chat:query')")
    @GetMapping("/conversation/{id}")
    public ResponseEntity<Map<String, Object>> detail(@PathVariable Long id,
                                                      @RequestParam(required = false) Long afterId) {
        return ResponseEntity.ok(chatService.adminConversationDetail(id, afterId));
    }

    @PreAuthorize("@ss.hasPermi('cms:chat:reply')")
    @Log(title = "客服回复", businessType = BusinessType.INSERT)
    @PostMapping("/conversation/reply")
    public AjaxResult reply(@RequestBody Map<String, Object> body) {
        Long conversationId = parseLong(body.get("conversationId"), "会话id不能为空");
        String msgType = body.get("msgType") == null ? "text" : String.valueOf(body.get("msgType"));
        String content = body.get("content") == null ? null : String.valueOf(body.get("content"));
        String adminName = com.ruoyi.common.utils.SecurityUtils.getUsername();
        ChatMessage msg = chatService.adminReply(conversationId, com.ruoyi.common.utils.SecurityUtils.getUserId(),
                adminName, msgType, content);
        return AjaxResult.successData(msg);
    }

    @PreAuthorize("@ss.hasPermi('cms:chat:query')")
    @PostMapping("/conversation/read/{id}")
    public AjaxResult read(@PathVariable Long id) {
        chatService.adminRead(id);
        return AjaxResult.success();
    }

    @PreAuthorize("@ss.hasPermi('cms:chat:close')")
    @Log(title = "结束客服会话", businessType = BusinessType.UPDATE)
    @PostMapping("/conversation/close/{id}")
    public AjaxResult close(@PathVariable Long id) {
        chatService.adminClose(id);
        return AjaxResult.success();
    }

    @PreAuthorize("@ss.hasPermi('cms:chat:remove')")
    @Log(title = "删除客服会话", businessType = BusinessType.DELETE)
    @DeleteMapping("/conversation/{id}")
    public ResponseEntity<Integer> remove(@PathVariable Long id) {
        return ResponseEntity.ok(chatService.adminDelete(id));
    }

    private Long parseLong(Object v, String msg) {
        if (v == null) {
            throw new com.ruoyi.common.exception.base.BaseException(msg);
        }
        try {
            return Long.valueOf(String.valueOf(v));
        } catch (NumberFormatException e) {
            throw new com.ruoyi.common.exception.base.BaseException(msg);
        }
    }
}
