import request from '@/utils/request'

/** PUT /api/teacher/profile，Body: { teaName, pic } */
export function updateTeacherProfile(payload) {
  return request.put('/teacher/profile', payload)
}
