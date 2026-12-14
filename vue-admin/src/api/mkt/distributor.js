import request from '@/utils/request'

// 查询分销商列表
export function listDistributor(query, pageReq) {
  return request({
    url: '/mkt/distributor/list',
    method: 'post',
    data: query,
    params: pageReq
  })
}

// 查询分销商详细
export function getDistributor(id) {
  return request({
    url: '/mkt/distributor/' + id,
    method: 'get'
  })
}

// 审核分销商（1通过 3拒绝）
export function auditDistributor(data) {
  return request({
    url: '/mkt/distributor/audit',
    method: 'post',
    data: data
  })
}

// 冻结 / 解冻（1正常 2冻结）
export function changeDistributorStatus(data) {
  return request({
    url: '/mkt/distributor/status',
    method: 'post',
    data: data
  })
}
