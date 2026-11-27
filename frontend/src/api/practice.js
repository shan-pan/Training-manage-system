import request from '@/utils/request'

/** GET /api/practice/all 或 GET /api/practice/teacher/{teacherId} */
export function listPractices(params = {}) {
  return params.teacherId
    ? request.get(`/practice/teacher/${params.teacherId}`)
    : request.get('/practice/all')
}

/** POST /api/practice */
export function savePractice(practice) {
  return request.post('/practice', practice)
}

/** PUT /api/practice */
export function updatePractice(practice) {
  return request.put('/practice', practice)
}

/** DELETE /api/practice/{id} */
export function deletePractice(id) {
  return request.delete(`/practice/${id}`)
}

/** GET /api/student-practice/practice/{practiceId} */
export function listPracticeSignups(practiceId) {
  return request.get(`/student-practice/practice/${practiceId}`)
}
