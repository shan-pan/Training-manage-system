import request from '@/utils/request'

/** GET /api/chapter/list/{courseId} */
export function listChapters(courseId) {
  return request.get(`/chapter/list/${courseId}`)
}

/** GET /api/chapter/course/{courseId} */
export function getChapterCourse(courseId) {
  return request.get(`/chapter/course/${courseId}`)
}

/** POST /api/chapter */
export function saveChapter(chapter) {
  return request.post('/chapter', chapter)
}

/** PUT /api/chapter */
export function updateChapter(chapter) {
  return request.put('/chapter', chapter)
}

/** DELETE /api/chapter/{id} */
export function deleteChapter(id) {
  return request.delete(`/chapter/${id}`)
}
