import studentRequest from '@/utils/studentRequest'
import request from '@/utils/request'

/** GET /api/progress/student/{stuId} */
export function listStudentProgress(stuId) {
  return studentRequest.get(`/progress/student/${stuId}`)
}

/** GET /api/progress/course/{couId}/students?classId= */
export function listCourseStudentProgress(couId, classId) {
  return request.get(`/progress/course/${couId}/students`, {
    params: classId ? { classId } : {}
  })
}

/** GET /api/progress/student/{stuId}/course/{couId} */
export function listChapterProgress(stuId, couId) {
  return studentRequest.get(`/progress/student/${stuId}/course/${couId}`)
}

/** POST /api/progress */
export function reportProgress(payload) {
  return studentRequest.post('/progress', payload)
}
