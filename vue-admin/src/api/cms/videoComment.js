import request from '@/utils/request'

// 查询视频评论列表
export function listVideoComment(query, pageReq) {
  return request({
    url: '/cms/videoComment/list',
    method: 'post',
    data: query || {},
    params: pageReq || {}
  })
}

// 查询视频评论详细
export function getVideoComment(id) {
  return request({
    url: '/cms/videoComment/' + id,
    method: 'get'
  })
}

// 审核评论：auditStatus 0待审 1通过 2拒绝
export function auditVideoComment(id, auditStatus) {
  return request({
    url: '/cms/videoComment/audit/' + id,
    method: 'post',
    params: { auditStatus }
  })
}

// 删除评论
export function delVideoComment(id) {
  return request({
    url: '/cms/videoComment/' + id,
    method: 'delete'
  })
}
