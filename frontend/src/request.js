import axios from 'axios'
import router from './router'

const request = axios.create({
  // 用代理时 baseURL 填空字符串或 /，请求会发到当前域（localhost:5173），然后 Vite proxy 转发到 8080
  // 这样就不存在跨域问题（浏览器认为请求发给自己）
  baseURL: '',
  timeout: 10000
})

// 请求拦截器：每次请求自动带上 token，不用每个接口单独写
request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器：统一处理错误
request.interceptors.response.use(
  response => response.data,
  error => {
    if (error.response?.status === 401) {
      // token 过期或无效，清除并跳回登录页
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      router.push('/login')
    } else {
      const msg = error.response?.data?.message || '请求失败'
      alert(msg)
    }
    return Promise.reject(error)
  }
)

export default request
