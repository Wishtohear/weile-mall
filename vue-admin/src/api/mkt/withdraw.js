import request from '@/utils/request'

// 查询提现列表
export function listWithdraw(query, pageReq) {
  return request({
    url: '/mkt/withdraw/list',
    method: 'post',
    data: query,
    params: pageReq
  })
}

// 审核提现（1通过 3拒绝）
export function auditWithdraw(data) {
  return request({
    url: '/mkt/withdraw/audit',
    method: 'post',
    data: data
  })
}

// 确认打款
export function payWithdraw(data) {
  return request({
    url: '/mkt/withdraw/pay',
    method: 'post',
    data: data
  })
}
