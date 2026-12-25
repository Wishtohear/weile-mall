import request from '@/sheep/request';

/**
 * VR 演示厅 API（S2 任务 2.6 / S5 任务 5.11）
 *
 * 后端接口：`/no-auth/vr/*`（免登录）
 */
export default {
  // 筛选维度（底部一级维度 + 二级取值）
  filter: (mode) =>
    request({
      url: '/no-auth/vr/filter',
      method: 'GET',
      params: { mode },
      custom: { showLoading: false, showError: false },
    }),
  // 材质（色卡）列表
  materialList: (groupId) =>
    request({
      url: '/no-auth/vr/material/list',
      method: 'GET',
      params: groupId ? { groupId } : {},
      custom: { showLoading: false, showError: false },
    }),
  // 户型（空间）列表
  spaceList: () =>
    request({
      url: '/no-auth/vr/space/list',
      method: 'GET',
      custom: { showLoading: false, showError: false },
    }),
  // 场景分页
  scenePage: (data, params) =>
    request({
      url: '/no-auth/vr/scene/page',
      method: 'POST',
      data: data || {},
      params: params || {},
      custom: { showLoading: false, showError: false },
    }),
  // 场景详情（独立场景页，参考 S07）
  scene: (id) =>
    request({
      url: '/no-auth/vr/scene/' + id,
      method: 'GET',
      custom: { showLoading: false, showError: false },
    }),
};
