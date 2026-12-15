import request from '@/sheep/request';

/**
 * 视频案例 API
 *
 * 实际后端路径见 docs/13 §12.4（与 docs/08 旧设计稿有两处差异，以实际为准）：
 *   - 列表是 `/no-auth/video/list`（不是 case/page）
 *   - 搜索字段是 `search`（不是 keyword）
 */
export default {
  // 视频系列列表（免登录）
  categoryList: () =>
    request({
      url: '/no-auth/video/category/list',
      method: 'GET',
      custom: { showLoading: false, showError: false },
    }),
  // 视频分页（免登录，仅上架，置顶优先）
  list: (data, params) =>
    request({
      url: '/no-auth/video/list',
      method: 'POST',
      data: data || {},
      params: params || {},
      custom: { showLoading: false, showError: false },
    }),
  // 视频详情（免登录；已登录时带 liked/collected）
  detail: (id) =>
    request({
      url: '/no-auth/video/detail/' + id,
      method: 'GET',
      custom: { showLoading: false, showError: false },
    }),
  // 播放量 +1
  view: (id) =>
    request({
      url: '/no-auth/video/view/' + id,
      method: 'POST',
      custom: { showLoading: false, showError: false },
    }),
  // 点赞/收藏切换（需登录）。type: 1点赞 2收藏
  interaction: (id, type) =>
    request({
      url: '/h5/video/interaction/' + id,
      method: 'POST',
      params: { type },
      custom: { auth: true },
    }),
  // 我的收藏 - 视频（需登录）
  collected: (params) =>
    request({
      url: '/h5/video/collected',
      method: 'POST',
      params: params || {},
      custom: { auth: true, showLoading: false },
    }),
  // 会员下载（需登录）：返回短时效签名地址 { url, expire, filename }
  download: (id) =>
    request({
      url: '/h5/video/download/' + id,
      method: 'GET',
      custom: { auth: true, showLoading: false },
    }),
  // 视频评论列表（免登录，仅已通过审核的评论）
  commentList: (videoId, params) =>
    request({
      url: '/no-auth/video/comment/list/' + videoId,
      method: 'GET',
      params: params || {},
      custom: { showLoading: false, showError: false },
    }),
  // 发表评论 / 回复（需登录）
  commentAdd: (videoId, data) =>
    request({
      url: '/h5/video/comment/' + videoId,
      method: 'POST',
      data: data || {},
      custom: { auth: true, showLoading: false },
    }),
  // 删除自己的评论（需登录）
  commentDelete: (commentId) =>
    request({
      url: '/h5/video/comment/' + commentId,
      method: 'DELETE',
      custom: { auth: true, showLoading: false },
    }),
};
