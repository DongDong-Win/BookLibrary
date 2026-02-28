//axios封装
import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

//统一前缀
const service = axios.create({
  baseURL: 'http://localhost:8081/api',
  timeout: 5000
})

//
service.interceptors.request.use(
  (config) => {
    // 直接从localStorage中获取token
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.msg || 'Error')
      return Promise.reject(new Error(res.msg || 'Error'))
    }
    return res
  },
  (error) => {
    if (error.response && error.response.status === 401) {
      // 直接清除localStorage中的token
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      localStorage.removeItem('username')
      localStorage.removeItem('email')
      localStorage.removeItem('phone')
      localStorage.removeItem('registerTime')
      localStorage.removeItem('userId')
      router.push('/login')
      ElMessage.error('登录已过期，请重新登录')
    } else {
      ElMessage.error(error.message || '系统错误')
    }
    return Promise.reject(error)
  }
)

export default service
