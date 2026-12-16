import request from '@/utils/request'

// 分享记录分页（商城域分页：page 从 0 开始 + size，响应 content/totalElements）
export function listShareLog(query, pageReq) {
  return request({
    url: '/mkt/shareLog/list',
    method: 'post',
    data: query || {},
    params: pageReq || {}
  })
}

// 导出分享记录（条件与列表一致）
export function exportShareLog(query) {
  return request({
    url: '/mkt/shareLog/export',
    method: 'get',
    params: query
  })
}
