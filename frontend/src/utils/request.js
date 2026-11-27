import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, clearAuth } from './auth'

/**
 * 教师端 axios 实例，自动携带教师 token。
 */
const service = axios.create({
  baseURL: '/api',
  timeout: 15000
})

service.interceptors.request.use(
  (config) => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = token.startsWith('Bearer ') ? token : `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

service.interceptors.response.use(
  (response) => {
    const body = response.data

    // 1) 标准 Result<T>：{ code, message, data }
    if (body && typeof body === 'object' && Object.prototype.hasOwnProperty.call(body, 'code')) {
      if (body.code === 200) return body.data
      const url = (response.config && response.config.url) || ''
      const isLoginRequest = url.includes('/auth/login')
      if (body.code === 401 && !isLoginRequest) clearAuth()
      const message = body.message || '请求失败'
      ElMessage.error(message)
      return Promise.reject(new Error(message))
    }

    // 2) 少数接口直接返回 { success, message, data, count }
    if (body && typeof body === 'object' && body.success === false) {
      const message = body.message || '请求失败'
      ElMessage.error(message)
      return Promise.reject(new Error(message))
    }

    // 3) 裸 List / Map / Boolean
    return body
  },
  (error) => {
    const status = error.response && error.response.status
    const data = error.response && error.response.data
    const url = (error.config && error.config.url) || ''
    const isLoginRequest = url.includes('/auth/login')
    const message = (data && data.message) || error.message || '网络异常，请稍后重试'
    if (status === 401 && !isLoginRequest) clearAuth()
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default service
