import request from '@/utils/request'

/** GET /api/student-course-appraise/course/{couId}/statistics */
export function getCourseAppraiseStatistics(couId) {
  return request.get(`/student-course-appraise/course/${couId}/statistics`)
}

/** GET /api/student-course-appraise/course/{couId} */
export function getCourseAppraises(couId) {
  return request.get(`/student-course-appraise/course/${couId}`)
}

/** DELETE /api/teacher/appraise/{id} */
export function deleteTeacherAppraise(id) {
  return request.delete(`/teacher/appraise/${id}`)
}
