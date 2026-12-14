import request from '@/utils/request'

// 会话分页
export function listChatConversation(query, pageReq) {
  return request({
    url: '/cms/chat/conversation/list',
    method: 'post',
    data: query || {},
    params: pageReq || {}
  })
}

// 会话详情（含消息）
export function getChatConversation(id, afterId) {
  return request({
    url: '/cms/chat/conversation/' + id,
    method: 'get',
    params: afterId ? { afterId } : {}
  })
}

// 客服回复
export function replyChatMessage(data) {
  return request({
    url: '/cms/chat/conversation/reply',
    method: 'post',
    data
  })
}

// 标记已读
export function readChatConversation(id) {
  return request({
    url: '/cms/chat/conversation/read/' + id,
    method: 'post'
  })
}

// 结束会话
export function closeChatConversation(id) {
  return request({
    url: '/cms/chat/conversation/close/' + id,
    method: 'post'
  })
}

// 删除会话
export function delChatConversation(id) {
  return request({
    url: '/cms/chat/conversation/' + id,
    method: 'delete'
  })
}

// ---------------- 外部平台对接 ----------------

export function listChatPlatform(query, pageReq) {
  return request({
    url: '/cms/chatPlatform/list',
    method: 'post',
    data: query || {},
    params: pageReq || {}
  })
}

export function getChatPlatform(id) {
  return request({
    url: '/cms/chatPlatform/' + id,
    method: 'get'
  })
}

export function addChatPlatform(data) {
  return request({
    url: '/cms/chatPlatform',
    method: 'post',
    data
  })
}

export function updateChatPlatform(data) {
  return request({
    url: '/cms/chatPlatform',
    method: 'put',
    data
  })
}

export function delChatPlatform(id) {
  return request({
    url: '/cms/chatPlatform/' + id,
    method: 'delete'
  })
}

export function testChatPlatform(id) {
  return request({
    url: '/cms/chatPlatform/test/' + id,
    method: 'post'
  })
}

export function listChatDeliveryLog(query, pageReq) {
  return request({
    url: '/cms/chatPlatform/log/list',
    method: 'post',
    data: query || {},
    params: pageReq || {}
  })
}
