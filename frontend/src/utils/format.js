const pad = (n) => String(n).padStart(2, '0')

/**
 * 只展示日期：yyyy-MM-dd
 */
export function formatDate(value) {
  if (!value) return '-'
  if (value instanceof Date) {
    return `${value.getFullYear()}-${pad(value.getMonth() + 1)}-${pad(value.getDate())}`
  }
  return String(value).replace('T', ' ').slice(0, 10)
}

/**
 * 统一展示后端 yyyy-MM-dd HH:mm:ss 格式的日期
 */
export function formatDateTime(value) {
  if (!value) return '-'
  if (value instanceof Date) {
    return `${value.getFullYear()}-${pad(value.getMonth() + 1)}-${pad(value.getDate())} ${pad(
      value.getHours()
    )}:${pad(value.getMinutes())}:${pad(value.getSeconds())}`
  }
  const text = String(value)
  return text.replace('T', ' ').slice(0, 19)
}

/**
 * stuStudyTime 单位为分钟，展示为小时 + 分钟
 */
export function formatMinutes(minutes) {
  const total = Number(minutes)
  if (!Number.isFinite(total) || total < 0) return '-'
  if (total < 60) return `${total} 分钟`
  const hours = Math.floor(total / 60)
  const rest = total % 60
  return rest ? `${hours} 小时 ${rest} 分钟` : `${hours} 小时`
}

/**
 * 课程价格：数据库为元（decimal）
 */
export function formatPrice(value) {
  const num = Number(value)
  if (!Number.isFinite(num)) return '-'
  return `¥${num.toFixed(2)}`
}

/**
 * 订单金额：按后端 amount_unit 展示。
 * - points（默认）：amount 为积分
 * - cent：amount 为分，换算为元
 */
export function formatOrderAmount(value, unit = 'points') {
  const num = Number(value)
  if (!Number.isFinite(num)) return '-'
  if (unit === 'cent') return `¥${(num / 100).toFixed(2)}`
  return `${num} 积分`
}

/**
 * clock 为 7 位打卡字符串，1 表示当天已打卡
 */
export function clockToDays(clock) {
  return String(clock || '')
    .padEnd(7, '0')
    .slice(0, 7)
    .split('')
}

export const weekLabels = ['周一', '周二', '周三', '周四', '周五', '周六', '周日']

export function truncate(text, length = 32) {
  const value = String(text || '')
  return value.length > length ? `${value.slice(0, length)}…` : value
}

export function stripHtml(text) {
  return String(text || '')
    .replace(/<[^>]*>/g, ' ')
    .replace(/&nbsp;/g, ' ')
    .replace(/\s+/g, ' ')
    .trim()
}
