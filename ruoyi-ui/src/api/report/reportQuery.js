import request from '@/utils/request'

export function listReportQuery(query) {
  return request({ url: '/report/reportQuery/list', method: 'get', params: query })
}

export function getReportQuery(id) {
  return request({ url: '/report/reportQuery/' + id, method: 'get' })
}
