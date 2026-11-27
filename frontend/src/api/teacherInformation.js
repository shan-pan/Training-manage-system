import request from '@/utils/request'

/** GET /api/information/list（服务端分页） */
export async function listInformation(params = { pageNum: 1, pageSize: 10 }) {
  return request.get('/information/list', { params })
}

/** GET /api/information/{id} */
export function getInformation(id) {
  return request.get(`/information/${id}`)
}

/** POST /api/information */
export function createInformation(payload) {
  return request.post('/information', payload)
}

/** PUT /api/information/{id} */
export function updateInformation(id, payload) {
  return request.put(`/information/${id}`, payload)
}

/** DELETE /api/information/{id} */
export function deleteInformation(id) {
  return request.delete(`/information/${id}`)
}

/** GET /api/information/comments（教师端全量评论分页） */
export function listAllComments(params = {}) {
  return request.get('/information/comments', { params })
}

/** GET /api/information/{id}/comments */
export function listInfoComments(infoId) {
  return request.get(`/information/${infoId}/comments`)
}

/** POST /api/information/{infoId}/comments */
export function createInfoComment(infoId, payload) {
  return request.post(`/information/${infoId}/comments`, payload)
}

/** DELETE /api/information/comments/{commentId} */
export function deleteInfoComment(commentId) {
  return request.delete(`/information/comments/${commentId}`)
}
