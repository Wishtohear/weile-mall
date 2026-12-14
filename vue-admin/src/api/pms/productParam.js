import request from '@/utils/request'

// 查询某商品的参数列表
export function listProductParam(productId) {
  return request({
    url: '/pms/productParam/list/' + productId,
    method: 'get'
  })
}

// 整批保存某商品的参数（先删后插）
export function saveProductParam(productId, params) {
  return request({
    url: '/pms/productParam/save/' + productId,
    method: 'post',
    data: params
  })
}
