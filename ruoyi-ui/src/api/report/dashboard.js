import request from '@/utils/request'

export function getStats() {
  return request({ url: '/report/dashboard/stats', method: 'get' })
}

export function getTrend() {
  return request({ url: '/report/dashboard/trend', method: 'get' })
}

export function getAttachment() {
  return request({ url: '/report/dashboard/attachment', method: 'get' })
}

export function getCompanyDistribution() {
  return request({ url: '/report/dashboard/companyDistribution', method: 'get' })
}

export function getTemplateUsage() {
  return request({ url: '/report/dashboard/templateUsage', method: 'get' })
}

export function getRecentReports() {
  return request({ url: '/report/dashboard/recentReports', method: 'get' })
}
