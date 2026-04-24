import request from './request'

export function getExportPreview() {
  return request({
    url: '/api/export/preview',
    method: 'get'
  })
}

export function downloadExcelApi() {
  return request({
    url: '/api/export/excel',
    method: 'get',
    responseType: 'blob' // 必须指定，否则文件会乱码
  })
}