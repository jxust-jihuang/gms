import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api/v1',
  timeout: 20000
})

// 请求拦截：自动携带令牌
request.interceptors.request.use((config) => {
  const raw = localStorage.getItem('gms_user')
  if (raw) {
    try {
      const token = JSON.parse(raw).token
      if (token) config.headers.Authorization = 'Bearer ' + token
    } catch (e) {
      /* 忽略损坏的本地缓存 */
    }
  }
  return config
})

let redirecting = false

// 响应拦截：统一解包 Result，统一提示错误
request.interceptors.response.use(
  (response) => {
    // 文件下载等二进制响应直接返回
    if (response.config.responseType === 'blob') {
      return response
    }
    const res = response.data
    if (res && res.code !== undefined && res.code !== 200) {
      ElMessage.error(res.message || '操作失败')
      return Promise.reject(new Error(res.message || '操作失败'))
    }
    return res ? res.data : res
  },
  (error) => {
    const status = error.response ? error.response.status : 0
    const data = error.response ? error.response.data : null
    const message = (data && data.message) || (status ? `请求失败（${status}）` : '网络异常，请检查网络或后端服务是否已启动')
    if (status === 401) {
      if (!redirecting) {
        redirecting = true
        ElMessage.error(message || '登录已过期，请重新登录')
        localStorage.removeItem('gms_user')
        const redirect = encodeURIComponent(window.location.pathname + window.location.search)
        setTimeout(() => {
          redirecting = false
          if (!window.location.pathname.startsWith('/login')) {
            window.location.href = '/login?redirect=' + redirect
          } else {
            window.location.reload()
          }
        }, 300)
      }
    } else {
      ElMessage.error(message)
    }
    return Promise.reject(new Error(message))
  }
)

export default request
