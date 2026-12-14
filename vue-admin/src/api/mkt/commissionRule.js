import request from '@/utils/request'

// 查询佣金规则列表
export function listCommissionRule(query, pageReq) {
  return request({
    url: '/mkt/commissionRule/list',
    method: 'post',
    data: query,
    params: pageReq
  })
}

// 查询佣金规则详细
export function getCommissionRule(id) {
  return request({
    url: '/mkt/commissionRule/' + id,
    method: 'get'
  })
}

// 新增佣金规则
export function addCommissionRule(data) {
  return request({
    url: '/mkt/commissionRule',
    method: 'post',
    data: data
  })
}

// 修改佣金规则
export function updateCommissionRule(data) {
  return request({
    url: '/mkt/commissionRule',
    method: 'put',
    data: data
  })
}

// 删除佣金规则
export function delCommissionRule(id) {
  return request({
    url: '/mkt/commissionRule/' + id,
    method: 'delete'
  })
}
