import request from '@/sheep/request';

export default {
  // 分销商详情
  agent: () =>
    request({
      url: '/h5/commission/agent',
      method: 'GET',
      custom: {
        showLoading: false,
        showError: false,
      },
    }),
  // 分销表单
  form: () =>
    request({
      url: '/h5/commission/agent/form',
      method: 'GET',
    }),
  // 申请分销商
  apply: (data) =>
    request({
      url: '/h5/commission/agent/apply',
      method: 'POST',
      data,
      custom: {
        showSuccess: true,
      },
    }),
  // 分销动态
  log: (params) =>
    request({
      url: '/h5/commission/log',
      method: 'GET',
      params,
    }),
  // 分销订单
  order: (params) =>
    request({
      url: '/h5/commission/order',
      method: 'GET',
      params,
    }),
  // 分销商品
  goods: (params) =>
    request({
      url: '/h5/commission/goods',
      method: 'GET',
      params,
    }),
  // 我的团队
  team: (params) =>
    request({
      url: '/h5/commission/agent/team',
      method: 'GET',
      params,
    }),
  // 佣金转余额
  transfer: (data) =>
    request({
      url: '/h5/commission/agent/transfer',
      method: 'POST',
      data,
    }),
};
