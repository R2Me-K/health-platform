import axios from 'axios'
import { ElMessage } from 'element-plus'

const api = axios.create({
  baseURL: 'http://localhost:8085',
  timeout: 10000
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    const user = JSON.parse(localStorage.getItem('user') || 'null')
    if (user && user.userId) {
      config.headers['X-User-Id'] = user.userId
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    return response
  },
  error => {
    ElMessage.error('请求失败：' + error.message)
    return Promise.reject(error)
  }
)

export default api

