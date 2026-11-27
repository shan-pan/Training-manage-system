import studentRequest from '@/utils/studentRequest'

/** POST /api/cart/add */
export function addToCart(stuId, couId) {
  return studentRequest.post('/cart/add', { stuId, couId })
}

/** DELETE /api/cart/remove */
export function removeFromCart(stuId, couId) {
  return studentRequest.delete('/cart/remove', { params: { stuId, couId } })
}

/** DELETE /api/cart/remove-batch */
export function removeBatchFromCart(stuId, couIds) {
  return studentRequest.delete('/cart/remove-batch', { data: { stuId, couIds } })
}

/** DELETE /api/cart/clear */
export function clearCart(stuId) {
  return studentRequest.delete('/cart/clear', { params: { stuId } })
}

/** GET /api/cart/check */
export async function checkCart(stuId, couId) {
  const result = await studentRequest.get('/cart/check', { params: { stuId, couId } })
  return Boolean(result && result.inCart)
}

/** GET /api/cart/list，返回购物车数组 */
export async function listCart(stuId) {
  const result = await studentRequest.get('/cart/list', { params: { stuId } })
  return (result && result.data) || []
}

/** GET /api/cart/count，返回数字 */
export async function getCartCount(stuId) {
  const result = await studentRequest.get('/cart/count', { params: { stuId } })
  return Number(result && result.count) || 0
}

/** POST /api/cart/checkout */
export function checkoutCart(stuId, couIds) {
  return studentRequest.post('/cart/checkout', { stuId, couIds })
}
