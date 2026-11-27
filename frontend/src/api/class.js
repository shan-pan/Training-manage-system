import request from '@/utils/request'

/** GET /api/class/list */
export function listClasses(query) {
  return request.get('/class/list', { params: query })
}

/** GET /api/class/all */
export function getAllClasses() {
  return request.get('/class/all')
}

/** GET /api/class/{id} */
export function getClass(id) {
  return request.get(`/class/${id}`)
}

/** POST /api/class */
export function saveClass(data) {
  return request.post('/class', data)
}

/** PUT /api/class */
export function updateClass(data) {
  return request.put('/class', data)
}

/** DELETE /api/class/{id} */
export function deleteClass(id) {
  return request.delete(`/class/${id}`)
}

/** GET /api/class/{classId}/students */
export function getClassStudents(classId) {
  return request.get(`/class/${classId}/students`)
}

/** GET /api/class/{classId}/available-students */
export function getAvailableStudents(classId) {
  return request.get(`/class/${classId}/available-students`)
}

/** POST /api/class/{classId}/students/{studentId} */
export function addStudentToClass(classId, studentId) {
  return request.post(`/class/${classId}/students/${studentId}`)
}

/** DELETE /api/class/{classId}/students/{studentId} */
export function removeStudentFromClass(classId, studentId) {
  return request.delete(`/class/${classId}/students/${studentId}`)
}

/** GET /api/class/{classId}/courses */
export function getClassCourses(classId) {
  return request.get(`/class/${classId}/courses`)
}

/** GET /api/class/{classId}/available-courses */
export function getAvailableCourses(classId) {
  return request.get(`/class/${classId}/available-courses`)
}

/** GET /api/class/{classId}/teachers */
export function getClassTeachers(classId) {
  return request.get(`/class/${classId}/teachers`)
}

/** POST /api/class/{classId}/teachers/{teacherId} */
export function addTeacherToClass(classId, teacherId) {
  return request.post(`/class/${classId}/teachers/${teacherId}`)
}

/** DELETE /api/class/{classId}/teachers/{teacherId} */
export function removeTeacherFromClass(classId, teacherId) {
  return request.delete(`/class/${classId}/teachers/${teacherId}`)
}

/** POST /api/class/{classId}/courses/{courseId} */
export function addCourseToClass(classId, courseId) {
  return request.post(`/class/${classId}/courses/${courseId}`)
}

/** DELETE /api/class/{classId}/courses/{courseId} */
export function removeCourseFromClass(classId, courseId) {
  return request.delete(`/class/${classId}/courses/${courseId}`)
}
