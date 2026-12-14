import request from '@/sheep/request';

export default {
  // 首页聚合数据（轮播/宫格/视频位/企业名片/品牌主张/介绍卡）
  homeIndex: () =>
    request({
      url: '/no-auth/home/index',
      method: 'GET',
      custom: {
        showLoading: false,
        showError: false,
      },
    }),
};
