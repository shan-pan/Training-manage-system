import studentRequest from '@/utils/studentRequest'

/** GET /api/student/order/list/{stuId} */
export async function listOrders(stuId) {
  return (await studentRequest.get(`/student/order/list/${stuId}`)) || []
}

/** GET /api/student/order/list-with-summary/{stuId} */
export async function listOrdersWithSummary(stuId) {
  return (await studentRequest.get(`/student/order/list-with-summary/${stuId}`)) || []
}

/** GET /api/student/order/detail/{orderId} */
export async function getOrderDetail(orderId) {
  return (await studentRequest.get(`/student/order/detail/${orderId}`)) || { order: null, details: [] }
}

/** GET /api/student/order/purchased-courses/{stuId} */
export async function getPurchasedCourses(stuId) {
  return (await studentRequest.get(`/student/order/purchased-courses/${stuId}`)) || []
}

/** POST /api/student/order/{id}/pay */
export function payOrder(orderId) {
  return studentRequest.post(`/student/order/${orderId}/pay`)
}

/** PUT /api/student/order/{id}/status */
export function updateOrderStatus(orderId, status) {
  return studentRequest.put(`/student/order/${orderId}/status`, { status })
}
