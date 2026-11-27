import studentRequest from '@/utils/studentRequest'

/** GET /api/information/list（服务端分页） */
export async function listInformation(params = { pageNum: 1, pageSize: 8 }) {
  return studentRequest.get('/information/list', { params })
}

/** GET /api/information/{id} */
export function getInformation(id) {
  return studentRequest.get(`/information/${id}`)
}

/** GET /api/information/{id}/comments */
export function listInfoComments(infoId) {
  return studentRequest.get(`/information/${infoId}/comments`)
}

/** POST /api/information/{infoId}/comments */
export function createInfoComment(infoId, payload) {
  return studentRequest.post(`/information/${infoId}/comments`, payload)
}

/** DELETE /api/information/comments/{commentId} */
export function deleteInfoComment(commentId) {
  return studentRequest.delete(`/information/comments/${commentId}`)
}

/** POST /api/information/{infoId}/like/{stuId} */
export function likeInfo(infoId, stuId) {
  return studentRequest.post(`/information/${infoId}/like/${stuId}`)
}

/** DELETE /api/information/{infoId}/like/{stuId} */
export function unlikeInfo(infoId, stuId) {
  return studentRequest.delete(`/information/${infoId}/like/${stuId}`)
}

/** POST /api/information/{infoId}/collect/{stuId} */
export function collectInfo(infoId, stuId) {
  return studentRequest.post(`/information/${infoId}/collect/${stuId}`)
}

/** DELETE /api/information/{infoId}/collect/{stuId} */
export function uncollectInfo(infoId, stuId) {
  return studentRequest.delete(`/information/${infoId}/collect/${stuId}`)
}

/** GET /api/information/{infoId}/like/status/{stuId} */
export function checkInfoLike(infoId, stuId) {
  return studentRequest.get(`/information/${infoId}/like/status/${stuId}`)
}

/** GET /api/information/{infoId}/collect/status/{stuId} */
export function checkInfoCollect(infoId, stuId) {
  return studentRequest.get(`/information/${infoId}/collect/status/${stuId}`)
}

/** POST /api/information/comments/{commentId}/like/{stuId} */
export function likeInfoComment(commentId, stuId) {
  return studentRequest.post(`/information/comments/${commentId}/like/${stuId}`)
}

/** DELETE /api/information/comments/{commentId}/like/{stuId} */
export function unlikeInfoComment(commentId, stuId) {
  return studentRequest.delete(`/information/comments/${commentId}/like/${stuId}`)
}

/** GET /api/information/comments/{commentId}/like/status/{stuId} */
export function checkInfoCommentLike(commentId, stuId) {
  return studentRequest.get(`/information/comments/${commentId}/like/status/${stuId}`)
}
