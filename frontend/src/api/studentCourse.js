import studentRequest from '@/utils/studentRequest'

/** GET /api/course/list（学生端默认只看上架课程） */
export function listCourses(query = {}) {
  const params = { status: 1, ...query }
  return studentRequest.get('/course/list', { params })
}

/** GET /api/course/search（学生端默认只看上架课程） */
export function searchCourses(query = {}) {
  const params = { status: 1, ...query }
  return studentRequest.get('/course/search', { params })
}

/** GET /api/course/hot-searches */
export function getHotSearches() {
  return studentRequest.get('/course/hot-searches')
}

/** GET /api/course/types */
export function getCourseTypes() {
  return studentRequest.get('/course/types')
}

/** GET /api/course/{id} */
export function getCourse(id) {
  return studentRequest.get(`/course/${id}`)
}

/** GET /api/chapter/list/{courseId} */
export function getCourseChapters(courseId) {
  return studentRequest.get(`/chapter/list/${courseId}`)
}

/** GET /api/practice/list/{courseId} */
export function getCoursePractices(courseId) {
  return studentRequest.get(`/practice/list/${courseId}`)
}

/** GET /api/student-course-appraise/course/{couId}/statistics */
export function getAppraiseStatistics(courseId) {
  return studentRequest.get(`/student-course-appraise/course/${courseId}/statistics`)
}

/** GET /api/student/course/purchased/{courseId} */
export async function checkPurchased(stuId, courseId) {
  const data = await studentRequest.get(`/student/course/purchased/${courseId}`)
  return data || { purchased: false }
}

/** POST /api/student/course/purchase */
export function purchaseCourse(payload) {
  return studentRequest.post('/student/course/purchase', payload)
}
