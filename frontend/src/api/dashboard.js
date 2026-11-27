import request from '@/utils/request'

/** GET /api/dashboard/stats */
export function getStats() {
  return request.get('/dashboard/stats')
}

/** GET /api/dashboard/latest-courses */
export function getLatestCourses() {
  return request.get('/dashboard/latest-courses')
}

/** GET /api/dashboard/latest-comments */
export function getLatestComments() {
  return request.get('/dashboard/latest-comments')
}

/** GET /api/dashboard/latest-purchases */
export function getLatestPurchases() {
  return request.get('/dashboard/latest-purchases')
}

/** GET /api/dashboard/teacher/stats */
export function getTeacherStats() {
  return request.get('/dashboard/teacher/stats')
}

/** GET /api/dashboard/trend */
export function getTrend(days = 7) {
  return request.get('/dashboard/trend', { params: { days } })
}
