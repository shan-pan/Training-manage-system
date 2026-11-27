import request from '@/utils/request'

/** GET /api/course-type/tree */
export function getCourseTypeTree() {
  return request.get('/course-type/tree')
}

/** POST /api/course-type */
export function createCourseType(payload) {
  return request.post('/course-type', payload)
}

/** PUT /api/course-type/{id} */
export function updateCourseType(id, payload) {
  return request.put(`/course-type/${id}`, payload)
}

/** DELETE /api/course-type/{id} */
export function deleteCourseType(id) {
  return request.delete(`/course-type/${id}`)
}
