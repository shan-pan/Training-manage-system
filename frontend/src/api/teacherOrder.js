import request from '@/utils/request'

/** GET /api/student/order/list-with-summary/{stuId} */
export async function listOrdersWithSummary(stuId) {
  return (await request.get(`/student/order/list-with-summary/${stuId}`)) || []
}

/** GET /api/student/order/detail/{orderId} */
export async function getOrderDetail(orderId) {
  return (await request.get(`/student/order/detail/${orderId}`)) || { order: null, details: [] }
}

/** GET /api/student/order/purchased-courses/{stuId} */
export async function getPurchasedCourses(stuId) {
  return (await request.get(`/student/order/purchased-courses/${stuId}`)) || []
}
