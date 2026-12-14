import request from '@/utils/request'

// 查询佣金流水列表
export function listCommissionLog(query, pageReq) {
  return request({
    url: '/mkt/commissionLog/list',
    method: 'post',
    data: query,
    params: pageReq
  })
}
