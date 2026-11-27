import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getStudentToken, clearStudentAuth } from './studentAuth'

/**
 * 学生端 axios 实例，自动携带学生 token（与教师端 token 分开存储）。
 */
const service = axios.create({
  baseURL: '/api',
  timeout: 15000
})

service.interceptors.request.use(
  (config) => {
    const token = getStudentToken()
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

    if (body && typeof body === 'object' && Object.prototype.hasOwnProperty.call(body, 'code')) {
      if (body.code === 200) {
        // 学生签到接口返回 {code,message,success}，没有 data，此时返回整个 body
        return body.data !== undefined ? body.data : body
      }
      if (body.code === 401) clearStudentAuth()
      const message = body.message || '请求失败'
      ElMessage.error(message)
      return Promise.reject(new Error(message))
    }

    if (body && typeof body === 'object' && body.success === false) {
      const message = body.message || '请求失败'
      ElMessage.error(message)
      return Promise.reject(new Error(message))
    }

    return body
  },
  (error) => {
    const status = error.response && error.response.status
    const data = error.response && error.response.data
    const message = (data && data.message) || error.message || '网络异常，请稍后重试'
    if (status === 401) clearStudentAuth()
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default service
