import request from '@/utils/request'

// 查询视频系列列表（树）
export function listVideoCategory() {
  return request({
    url: '/cms/videoCategory/list',
    method: 'post'
  })
}

// 查询视频系列详细
export function getVideoCategory(id) {
  return request({
    url: '/cms/videoCategory/' + id,
    method: 'get'
  })
}

// 新增视频系列
export function addVideoCategory(data) {
  return request({
    url: '/cms/videoCategory',
    method: 'post',
    data: data
  })
}

// 修改视频系列
export function updateVideoCategory(data) {
  return request({
    url: '/cms/videoCategory',
    method: 'put',
    data: data
  })
}

// 删除视频系列
export function delVideoCategory(id) {
  return request({
    url: '/cms/videoCategory/' + id,
    method: 'delete'
  })
}
