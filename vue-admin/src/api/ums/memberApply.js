import request from '@/utils/request'

// 查询会员申请列表
export function listMemberApply(query, pageReq) {
  return request({
    url: '/ums/memberApply/list',
    method: 'post',
    data: query,
    params: pageReq
  })
}

// 查询会员申请详细
export function getMemberApply(id) {
  return request({
    url: '/ums/memberApply/' + id,
    method: 'get'
  })
}

// 审核会员申请（1通过 2拒绝）
export function auditMemberApply(data) {
  return request({
    url: '/ums/memberApply/audit',
    method: 'post',
    data: data
  })
}
