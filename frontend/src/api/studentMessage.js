import studentRequest from '@/utils/studentRequest'

/** GET /api/message/list */
export function listMessages(params = {}) {
  return studentRequest.get('/message/list', { params })
}

/** GET /api/message/unread-count */
export function getUnreadCount() {
  return studentRequest.get('/message/unread-count')
}

/** GET /api/message/summary */
export function getMessageSummary() {
  return studentRequest.get('/message/summary')
}

/** PUT /api/message/{id}/read */
export function markMessageRead(id) {
  return studentRequest.put(`/message/${id}/read`)
}

/** PUT /api/message/read-all */
export function markAllMessagesRead() {
  return studentRequest.put('/message/read-all')
}

/** DELETE /api/message/{id} */
export function deleteMessage(id) {
  return studentRequest.delete(`/message/${id}`)
}
