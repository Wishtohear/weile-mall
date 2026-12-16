import request from '@/utils/request'

// 查询积分流水列表（商城域分页：page 从 0 开始 + size）
export function listIntegralHistory(query, pageReq) {
  return request({
    url: '/act/integralHistory/list',
    method: 'post',
    data: query || {},
    params: pageReq || {}
  })
}

// 导出积分流水
export function exportIntegralHistory(query) {
  return request({
    url: '/act/integralHistory/export',
    method: 'get',
    params: query
  })
}
