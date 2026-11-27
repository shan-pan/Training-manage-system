import studentRequest from '@/utils/studentRequest'

/** GET /api/student-practice/check/{studentId}/{practiceId} */
export function checkPracticeEnrollment(studentId, practiceId) {
  return studentRequest.get(`/student-practice/check/${studentId}/${practiceId}`)
}

/** POST /api/student-practice，Body: { stuId, praId } */
export function signupPractice(payload) {
  return studentRequest.post('/student-practice', payload)
}

/** DELETE /api/student-practice/student/{studentId}/practice/{practiceId} */
export function cancelPractice(studentId, practiceId) {
  return studentRequest.delete(
    `/student-practice/student/${studentId}/practice/${practiceId}`
  )
}

/** GET /api/student-practice/student/{studentId} */
export function getMyStudentPractices(studentId) {
  return studentRequest.get(`/student-practice/student/${studentId}`)
}
