import request from '@/utils/request'

/** GET /api/topic-question/list（返回分页对象里的 list） */
export async function listTopicQuestions(params = {}) {
  const data = await request.get('/topic-question/list', { params })
  return (data && data.list) || []
}

/** GET /api/topic-question/{id} */
export function getTopicQuestion(id) {
  return request.get(`/topic-question/${id}`)
}

/** GET /api/topic-question/types */
export function getTopicTypes() {
  return request.get('/topic-question/types')
}

/** GET /api/topic-question/{id}/comments */
export function listTopicComments(id) {
  return request.get(`/topic-question/${id}/comments`)
}

/** POST /api/topic-question/{id}/comments */
export function createTopicComment(id, payload) {
  return request.post(`/topic-question/${id}/comments`, payload)
}

/** DELETE /api/topic-question/comments/{commentId} */
export function deleteTopicComment(commentId) {
  return request.delete(`/topic-question/comments/${commentId}`)
}

/** GET /api/topic-question/comments/{commentId}/replies */
export function getTopicReplies(commentId) {
  return request.get(`/topic-question/comments/${commentId}/replies`)
}

/** GET /api/topic-question/{id}/images */
export function getTopicImages(id) {
  return request.get(`/topic-question/${id}/images`)
}

/** PUT /api/topic-question/{id}/adopt */
export function adoptQuestion(id) {
  return request.put(`/topic-question/${id}/adopt`)
}

/** PUT /api/topic-question/{id}/cancel-adopt */
export function cancelAdoptQuestion(id) {
  return request.put(`/topic-question/${id}/cancel-adopt`)
}

/** PUT /api/topic-question/batch-adopt */
export function batchAdoptQuestions(ids) {
  return request.put('/topic-question/batch-adopt', { ids })
}

/** PUT /api/topic-question/{id}/reject */
export function rejectQuestion(id) {
  return request.put(`/topic-question/${id}/reject`)
}

/** DELETE /api/topic-question/delete/{id} */
export function deleteTopicQuestion(id) {
  return request.delete(`/topic-question/delete/${id}`)
}
