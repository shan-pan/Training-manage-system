import studentRequest from '@/utils/studentRequest'

/** GET /api/student-course-appraise/student-course?couId= */
export function getMyCourseAppraise(couId) {
  return studentRequest.get('/student-course-appraise/student-course', {
    params: { couId }
  })
}

/** POST /api/student-course-appraise/submit */
export function submitAppraise(payload) {
  return studentRequest.post('/student-course-appraise/submit', payload)
}

/** GET /api/student-course-appraise/my-appraises */
export function getMyAppraises() {
  return studentRequest.get('/student-course-appraise/my-appraises')
}

/** DELETE /api/student-course-appraise/{id} */
export function deleteAppraise(id) {
  return studentRequest.delete(`/student-course-appraise/${id}`)
}
