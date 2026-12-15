import request from '@/utils/request'

// 查询会员余额流水列表
export function listBalanceLog(query, pageReq) {
  return request({
    url: '/ums/balanceLog/list',
    method: 'post',
    data: query || {},
    params: pageReq || {}
  })
}
