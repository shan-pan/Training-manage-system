import request from '@/utils/request'

/** GET /api/student/list */
export function listStudents(query) {
  return request.get('/student/list', { params: query })
}

/** GET /api/student/all-active */
export function getAllActiveStudents() {
  return request.get('/student/all-active')
}

/** GET /api/student/{id} */
export function getStudent(id) {
  return request.get(`/student/${id}`)
}

/** POST /api/student */
export function saveStudent(student) {
  return request.post('/student', student)
}

/**
 * POST /api/student/with-user
 * Body: { username, password, stuName, stuStudyTime, stuScore, clock }
 */
export function createStudentWithUser(payload) {
  return request.post('/student/with-user', payload)
}

/** PUT /api/student */
export function updateStudent(student) {
  return request.put('/student', student)
}

/** DELETE /api/student/{id} */
export function deleteStudent(id) {
  return request.delete(`/student/${id}`)
}
