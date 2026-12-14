import request from '@/sheep/request';

/**
 * 在线客服 API（REST + 轮询）
 *
 * 后端接口：
 *   - GET  /no-auth/chat/config          欢迎语 + 猜你想问
 *   - GET  /h5/chat/poll?afterId=&limit= 拉取会话与增量消息（需登录）
 *   - POST /h5/chat/send                 发送消息 {msgType,content}（需登录）
 *   - POST /h5/chat/read                 标记已读（需登录）
 */
export default {
  // 客服配置（免登录）
  config: () =>
    request({
      url: '/no-auth/chat/config',
      method: 'GET',
      custom: { showLoading: false, showError: false },
    }),
  // 拉取会话与增量消息
  poll: (params) =>
    request({
      url: '/h5/chat/poll',
      method: 'GET',
      params: params || {},
      custom: { auth: true, showLoading: false, showError: false },
    }),
  // 发送消息
  send: (data) =>
    request({
      url: '/h5/chat/send',
      method: 'POST',
      data: data || {},
      custom: { auth: true, showLoading: false },
    }),
  // 标记已读
  read: () =>
    request({
      url: '/h5/chat/read',
      method: 'POST',
      custom: { auth: true, showLoading: false, showError: false },
    }),
};
