import request from '@/utils/request'

/** GET /api/course/types */
export function getCourseTypes() {
  return request.get('/course/types')
}

/**
 * GET /api/course/list
 * 后端 CourseQueryVO.couTypeIds 为 List<Long>；单值可正常筛选，
 * 因此这里只发送级联路径的最后一级 typeId。
 */
export function listCourses(query = {}) {
  const params = { ...query }
  if (Array.isArray(params.couTypeIds) && params.couTypeIds.length) {
    params.couTypeIds = params.couTypeIds[params.couTypeIds.length - 1]
  } else {
    delete params.couTypeIds
  }
  return request.get('/course/list', { params })
}

/** GET /api/course/{id} */
export function getCourse(id) {
  return request.get(`/course/${id}`)
}

/**
 * GET /api/course/detail/{courseId}
 * 教师端不传 stuId：不返回学生个人字段，也不计入点击量。
 */
export function getCourseDetail(courseId) {
  return request.get(`/course/detail/${courseId}`)
}

/** POST /api/course */
export function saveCourse(course) {
  return request.post('/course', course)
}

/** PUT /api/course */
export function updateCourse(course) {
  return request.put('/course', course)
}

/** DELETE /api/course/{id} */
export function deleteCourse(id) {
  return request.delete(`/course/${id}`)
}

/** PUT /api/course/{id}/status */
export function updateCourseStatus(id, status) {
  return request.put(`/course/${id}/status`, { status })
}
