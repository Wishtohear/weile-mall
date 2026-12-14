import request from '@/utils/request'

// 查询视频案例列表
export function listVideoCase(query, pageReq) {
  return request({
    url: '/cms/videoCase/list',
    method: 'post',
    data: query,
    params: pageReq
  })
}

// 查询视频案例详细
export function getVideoCase(id) {
  return request({
    url: '/cms/videoCase/' + id,
    method: 'get'
  })
}

// 新增视频案例
export function addVideoCase(data) {
  return request({
    url: '/cms/videoCase',
    method: 'post',
    data: data
  })
}

// 修改视频案例
export function updateVideoCase(data) {
  return request({
    url: '/cms/videoCase',
    method: 'put',
    data: data
  })
}

// 删除视频案例
export function delVideoCase(id) {
  return request({
    url: '/cms/videoCase/' + id,
    method: 'delete'
  })
}
