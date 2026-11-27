import studentRequest from '@/utils/studentRequest'

/** POST /api/student/login */
export function studentLogin(payload) {
  return studentRequest.post('/student/login', payload)
}

/** GET /api/student/profile（Header: Authorization） */
export function getStudentProfile() {
  return studentRequest.get('/student/profile')
}

/** POST /api/student/checkin（Header: Authorization） */
export function studentCheckin(payload = {}) {
  return studentRequest.post('/student/checkin', payload)
}
