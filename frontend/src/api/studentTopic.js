import studentRequest from '@/utils/studentRequest'

/** GET /api/topic-question/list?pageNum=&pageSize=（返回分页对象里的 list） */
export async function listTopicQuestions(params = {}) {
  const data = await studentRequest.get('/topic-question/list', { params })
  return (data && data.list) || []
}

/** GET /api/topic-question/{id} */
export function getTopicQuestion(id) {
  return studentRequest.get(`/topic-question/${id}`)
}

/** POST /api/topic-question/create */
export function createTopicQuestion(payload) {
  return studentRequest.post('/topic-question/create', payload)
}

/** PUT /api/topic-question/update/{id} */
export function updateTopicQuestion(id, payload) {
  return studentRequest.put(`/topic-question/update/${id}`, payload)
}

/** DELETE /api/topic-question/delete/{id} */
export function deleteTopicQuestion(id) {
  return studentRequest.delete(`/topic-question/delete/${id}`)
}

/** GET /api/topic-question/types */
export function getTopicTypes() {
  return studentRequest.get('/topic-question/types')
}

/** GET /api/topic-question/{id}/comments */
export function listTopicComments(id) {
  return studentRequest.get(`/topic-question/${id}/comments`)
}

/** POST /api/topic-question/{id}/comments */
export function createTopicComment(id, payload) {
  return studentRequest.post(`/topic-question/${id}/comments`, payload)
}

/** DELETE /api/topic-question/comments/{commentId} */
export function deleteTopicComment(commentId) {
  return studentRequest.delete(`/topic-question/comments/${commentId}`)
}

/** GET /api/topic-question/comments/{commentId}/replies */
export function getTopicReplies(commentId) {
  return studentRequest.get(`/topic-question/comments/${commentId}/replies`)
}

/** GET /api/topic-question/{id}/images */
export function getTopicImages(id) {
  return studentRequest.get(`/topic-question/${id}/images`)
}

/** POST /api/topic-question/{id}/images */
export function addTopicImages(id, urls) {
  return studentRequest.post(`/topic-question/${id}/images`, { urls })
}

/** DELETE /api/topic-question/images/{imageId} */
export function deleteTopicImage(imageId) {
  return studentRequest.delete(`/topic-question/images/${imageId}`)
}

/** POST /api/topic-question/like/{id}?stuId= */
export function likeTopicQuestion(id, stuId) {
  return studentRequest.post(`/topic-question/like/${id}`, null, { params: { stuId } })
}

/** POST /api/topic-question/collect/{id}?stuId= */
export function collectTopicQuestion(id, stuId) {
  return studentRequest.post(`/topic-question/collect/${id}`, null, { params: { stuId } })
}

/* ------------------ 评论点赞 ------------------ */

export function likeTopicComment(commentId, stuId) {
  return studentRequest.post(`/topic-question/comments/${commentId}/like/${stuId}`)
}

export function unlikeTopicComment(commentId, stuId) {
  return studentRequest.delete(`/topic-question/comments/${commentId}/like/${stuId}`)
}

export function checkTopicCommentLike(commentId, stuId) {
  return studentRequest.get(`/topic-question/comments/${commentId}/like/status/${stuId}`)
}
