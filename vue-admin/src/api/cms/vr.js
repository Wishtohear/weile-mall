import request from '@/utils/request'

// 查询 VR 场景分页
export function listVrScene(query) {
  return request({
    url: '/cms/vrScene/list',
    method: 'post',
    params: query,
    data: query
  })
}

export function getVrScene(id) {
  return request({
    url: '/cms/vrScene/' + id,
    method: 'get'
  })
}

export function addVrScene(data) {
  return request({
    url: '/cms/vrScene',
    method: 'post',
    data: data
  })
}

export function updateVrScene(data) {
  return request({
    url: '/cms/vrScene',
    method: 'put',
    data: data
  })
}

export function delVrScene(id) {
  return request({
    url: '/cms/vrScene/' + id,
    method: 'delete'
  })
}

// VR 材质
export function listVrMaterial(query) {
  return request({
    url: '/cms/vrMaterial/list',
    method: 'post',
    data: query || {}
  })
}

export function getVrMaterial(id) {
  return request({
    url: '/cms/vrMaterial/' + id,
    method: 'get'
  })
}

export function addVrMaterial(data) {
  return request({
    url: '/cms/vrMaterial',
    method: 'post',
    data: data
  })
}

export function updateVrMaterial(data) {
  return request({
    url: '/cms/vrMaterial',
    method: 'put',
    data: data
  })
}

export function delVrMaterial(id) {
  return request({
    url: '/cms/vrMaterial/' + id,
    method: 'delete'
  })
}

// VR 户型
export function listVrSpace() {
  return request({
    url: '/cms/vrSpace/list',
    method: 'post'
  })
}

export function getVrSpace(id) {
  return request({
    url: '/cms/vrSpace/' + id,
    method: 'get'
  })
}

export function addVrSpace(data) {
  return request({
    url: '/cms/vrSpace',
    method: 'post',
    data: data
  })
}

export function updateVrSpace(data) {
  return request({
    url: '/cms/vrSpace',
    method: 'put',
    data: data
  })
}

export function delVrSpace(id) {
  return request({
    url: '/cms/vrSpace/' + id,
    method: 'delete'
  })
}

// VR 筛选维度
export function listVrFilter(query) {
  return request({
    url: '/cms/vrFilter/list',
    method: 'post',
    data: query || {}
  })
}

export function getVrFilter(id) {
  return request({
    url: '/cms/vrFilter/' + id,
    method: 'get'
  })
}

export function addVrFilter(data) {
  return request({
    url: '/cms/vrFilter',
    method: 'post',
    data: data
  })
}

export function updateVrFilter(data) {
  return request({
    url: '/cms/vrFilter',
    method: 'put',
    data: data
  })
}

export function delVrFilter(id) {
  return request({
    url: '/cms/vrFilter/' + id,
    method: 'delete'
  })
}
