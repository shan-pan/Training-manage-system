import request from '@/utils/request'

/** GET /api/admin/violations/context */
export function listContextViolations(params = {}) {
  return request.get('/admin/violations/context', { params })
}

/** GET /api/admin/violations/image */
export function listImageViolations(params = {}) {
  return request.get('/admin/violations/image', { params })
}

/** GET /api/admin/violations/summary */
export function getViolationSummary() {
  return request.get('/admin/violations/summary')
}

/** PUT /api/admin/violations/{type}/{id}/handle */
export function handleViolation(type, id) {
  return request.put(`/admin/violations/${type}/${id}/handle`)
}
