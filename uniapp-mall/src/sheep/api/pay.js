import request from '@/sheep/request';

export default {
  // 预支付
  prepay: (data) =>
    request({
      url: '/h5/order/orderPay',
      method: 'POST',
      data,
      custom: {
        loadingMsg: '支付中',
      },
    }),
  // 发起提现
  withdraw: {
    list: (params) =>
      request({
        url: '/h5/withdraw',
        method: 'GET',
        params,
        custom: {
          auth: true,
        },
      }),
    rules: () =>
      request({
        url: '/h5/withdraw/rules',
        method: 'GET',
        custom: {
          auth: true,
        },
      }),
    apply: (data) =>
      request({
        url: '/h5/withdraw/apply',
        method: 'POST',
        data,
        custom: {
          loadingMsg: '申请中',
          auth: true,
        },
      }),
  },
};
