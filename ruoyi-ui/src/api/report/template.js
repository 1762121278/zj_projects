import request from '@/utils/request'

export function listTemplate(query) {
  return request({ url: '/report/template/list', method: 'get', params: query })
}

export function listTemplateAll() {
  return request({ url: '/report/template/all', method: 'get' })
}

export function getTemplate(id) {
  return request({ url: '/report/template/' + id, method: 'get' })
}

export function addTemplate(data) {
  return request({ url: '/report/template', method: 'post', data: data })
}

export function updateTemplate(data) {
  return request({ url: '/report/template', method: 'put', data: data })
}

export function delTemplate(ids) {
  return request({ url: '/report/template/' + ids, method: 'delete' })
}

export function exportTemplate(id) {
  return request({ url: '/report/template/export/' + id, method: 'get', responseType: 'blob' })
}

export function importTemplate(data) {
  return request({ url: '/report/template/import', method: 'post', data: data, headers: { 'Content-Type': 'multipart/form-data' } })
}
