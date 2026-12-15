import request from '@/utils/request'

// 查询视频下载记录列表
export function listVideoDownload(query, pageReq) {
  return request({
    url: '/cms/videoDownload/list',
    method: 'post',
    data: query || {},
    params: pageReq || {}
  })
}
