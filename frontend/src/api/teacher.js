import request from '@/utils/request'

/** GET /api/teacher/list */
export function listTeachers() {
  return request.get('/teacher/list')
}

/** GET /api/teacher/{id} */
export function getTeacher(id) {
  return request.get(`/teacher/${id}`)
}

/** POST /api/teacher */
export function createTeacher(payload) {
  return request.post('/teacher', payload)
}

/** PUT /api/teacher/{id} */
export function updateTeacher(id, payload) {
  return request.put(`/teacher/${id}`, payload)
}

/** DELETE /api/teacher/{id} */
export function deleteTeacher(id) {
  return request.delete(`/teacher/${id}`)
}

/** PUT /api/teacher/{id}/password */
export function changeTeacherPassword(id, oldPassword, newPassword) {
  return request.put(`/teacher/${id}/password`, { oldPassword, newPassword })
}

/** GET /api/teacher/{id}/account */
export function getTeacherAccount(id) {
  return request.get(`/teacher/${id}/account`)
}

/** GET /api/teacher/{teacherId}/classes */
export function getTeacherClasses(teacherId) {
  return request.get(`/teacher/${teacherId}/classes`)
}
