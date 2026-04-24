import request from './request'

// 获取真实财务报表数据
export function getFinanceReportApi() {
  return request({
    url: '/api/finance/report',
    method: 'get'
  })
}