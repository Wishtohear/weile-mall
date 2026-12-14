import request from '@/sheep/request';

/**
 * 会员中心扩展 API：收藏、会员申请、预约申请
 */
export default {
  favorite: {
    // 收藏/取消收藏切换。bizType: 1商品 2视频案例 3产品介绍
    toggle: (bizType, bizId) =>
      request({
        url: '/h5/member/favorite/toggle',
        method: 'POST',
        params: { bizType, bizId },
        custom: { auth: true, showLoading: false },
      }),
    // 是否已收藏
    check: (bizType, bizId) =>
      request({
        url: '/h5/member/favorite/check',
        method: 'GET',
        params: { bizType, bizId },
        custom: { showLoading: false, showError: false },
      }),
    // 收藏分页（含标题/主图/价格）
    page: (params) =>
      request({
        url: '/h5/member/favorite/page',
        method: 'GET',
        params: params || {},
        custom: { auth: true, showLoading: false },
      }),
    // 收藏业务id列表
    ids: (bizType) =>
      request({
        url: '/h5/member/favorite/ids',
        method: 'GET',
        params: bizType ? { bizType } : {},
        custom: { auth: true, showLoading: false },
      }),
  },
  apply: {
    // 提交企业/门店/代理申请。applyType: 1企业 2门店 3代理
    submit: (data) =>
      request({
        url: '/h5/member/apply/submit',
        method: 'POST',
        data,
        custom: { auth: true },
      }),
    // 我的申请记录
    my: (params) =>
      request({
        url: '/h5/member/apply/my',
        method: 'GET',
        params: params || {},
        custom: { auth: true, showLoading: false },
      }),
  },
  appointment: {
    // 提交预约申请
    create: (data) =>
      request({
        url: '/h5/appointment/create',
        method: 'POST',
        data,
        custom: { auth: true },
      }),
    // 我的预约记录
    my: (params) =>
      request({
        url: '/h5/appointment/my',
        method: 'GET',
        params: params || {},
        custom: { auth: true, showLoading: false },
      }),
  },
  // 会员二维码（小程序码），返回 base64
  qrcode: (params) =>
    request({
      url: '/h5/member/wechat/code',
      method: 'GET',
      params: params || {},
      custom: { showLoading: false, showError: false },
    }),
};
