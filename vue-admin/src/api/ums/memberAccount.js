import request from '@/utils/request'

// 查询会员账户列表（商城域分页：page 从 0 开始 + size）
export function listMemberAccount(query, pageReq) {
  return request({
    url: '/ums/memberAccount/list',
    method: 'post',
    data: query || {},
    params: pageReq || {}
  })
}

// 查询会员账户详情（按 memberId）
export function getMemberAccount(memberId) {
  return request({
    url: '/ums/memberAccount/' + memberId,
    method: 'get'
  })
}

// 修改会员账户
// 注意：后端 MemberAccountService.update 用 updateById 全字段写入
// （mybatis-plus update-strategy=ignored），必须提交「先查详情再合并」的完整对象
export function updateMemberAccount(data) {
  return request({
    url: '/ums/memberAccount',
    method: 'put',
    data: data
  })
}
