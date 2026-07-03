import request from '@/utils/request'

export function listReport(query) {
  return request({ url: '/report/reportList/list', method: 'get', params: query })
}

export function getReport(id) {
  return request({ url: '/report/reportList/' + id, method: 'get' })
}

export function getTemplateFields(templateId) {
  return request({ url: '/report/reportList/templateFields/' + templateId, method: 'get' })
}

export function addReport(data) {
  return request({ url: '/report/reportList', method: 'post', data: data, headers: { 'Content-Type': 'multipart/form-data' } })
}

export function updateReport(data) {
  return request({ url: '/report/reportList', method: 'put', data: data, headers: { 'Content-Type': 'multipart/form-data' } })
}

export function delReport(ids) {
  return request({ url: '/report/reportList/' + ids, method: 'delete' })
}


