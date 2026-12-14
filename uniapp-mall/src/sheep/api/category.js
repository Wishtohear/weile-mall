import request from '@/sheep/request';

export default {
  list: (params) =>
    request({
      url: '/no-auth/category/all-categories',
      method: 'GET',
      params,
    }),
  // 分类树（嵌套 children），产品中心系列 tab + 左侧二级分类用
  tree: () =>
    request({
      url: '/no-auth/category/tree',
      method: 'GET',
      custom: {
        showLoading: false,
        showError: false,
      },
    }),
};
