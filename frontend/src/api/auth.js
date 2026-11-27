import request from '@/utils/request'

/** POST /api/auth/login */
export function login(payload) {
  return request.post('/auth/login', payload)
}

/** GET /api/teacher/current */
export function getCurrentTeacher() {
  return request.get('/teacher/current')
}
