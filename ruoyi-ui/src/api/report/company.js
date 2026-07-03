import request from '@/utils/request'

export function listCompany(query) {
  return request({ url: '/report/company/list', method: 'get', params: query })
}

export function listCompanyAll() {
  return request({ url: '/report/company/all', method: 'get' })
}

export function getCompany(id) {
  return request({ url: '/report/company/' + id, method: 'get' })
}

export function addCompany(data) {
  return request({ url: '/report/company', method: 'post', data: data })
}

export function updateCompany(data) {
  return request({ url: '/report/company', method: 'put', data: data })
}

export function delCompany(ids) {
  return request({ url: '/report/company/' + ids, method: 'delete' })
}
