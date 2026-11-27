import studentRequest from '@/utils/studentRequest'

/** GET /api/student/score/summary */
export function getScoreSummary() {
  return studentRequest.get('/student/score/summary')
}

/** GET /api/student/score/details */
export function getScoreDetails(params = {}) {
  return studentRequest.get('/student/score/details', { params })
}

/** GET /api/student/situation */
export function getSituation(params = {}) {
  return studentRequest.get('/student/situation', { params })
}

/** GET /api/student/overview */
export function getOverview() {
  return studentRequest.get('/student/overview')
}
