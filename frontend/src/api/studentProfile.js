import studentRequest from '@/utils/studentRequest'

/** GET /api/student/student-class/student/{stuId} */
export function getStudentClasses(stuId) {
  return studentRequest.get(`/student/student-class/student/${stuId}`)
}

/** GET /api/student/student-class/courses/{stuId} */
export function getStudentClassCourses(stuId) {
  return studentRequest.get(`/student/student-class/courses/${stuId}`)
}

/* ------------------ 收藏 ------------------ */

export function listCollections(stuId) {
  return studentRequest.get(`/student/collection/list/${stuId}`)
}

export function addCollection(stuId, couId) {
  return studentRequest.post('/student/collection/add', null, { params: { stuId, couId } })
}

export function removeCollection(stuId, couId) {
  return studentRequest.delete('/student/collection/remove', { params: { stuId, couId } })
}

export function getCollectionCount(couId) {
  return studentRequest.get(`/student/collection/count/${couId}`)
}

export function checkCollection(stuId, couId) {
  return studentRequest.get('/student/collection/check', { params: { stuId, couId } })
}

/* ------------------ 点赞 ------------------ */

export function listFancies(stuId) {
  return studentRequest.get(`/student/fancy/list/${stuId}`)
}

export function addFancy(stuId, couId) {
  return studentRequest.post('/student/fancy/add', null, { params: { stuId, couId } })
}

export function removeFancy(stuId, couId) {
  return studentRequest.delete('/student/fancy/remove', { params: { stuId, couId } })
}

export function getFancyCount(couId) {
  return studentRequest.get(`/student/fancy/count/${couId}`)
}

export function checkFancy(stuId, couId) {
  return studentRequest.get('/student/fancy/check', { params: { stuId, couId } })
}

/** PUT /api/student/profile */
export function updateStudentProfile(payload) {
  return studentRequest.put('/student/profile', payload)
}
