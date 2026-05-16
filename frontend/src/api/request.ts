import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useAppStore } from '@/stores'

const request = axios.create({
  baseURL: '',
  timeout: 15000
})

request.interceptors.request.use(
  (config) => {
    const store = useAppStore()
    if (store.token) {
      config.headers.Authorization = `Bearer ${store.token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== undefined && res.code !== 200 && res.code !== 0) {
      ElMessage.error(res.msg || res.message || '请求失败')
      return Promise.reject(new Error(res.msg || res.message || '请求失败'))
    }
    return res
  },
  (error) => {
    if (error.response && error.response.status === 401) {
      const store = useAppStore()
      store.logout()
      window.location.href = '/login'
    } else if (error.response && error.response.data) {
      const msg = error.response.data.message || error.response.data.msg || '网络错误'
      ElMessage.error(msg)
    } else {
      ElMessage.error(error.message || '网络连接失败或服务未启动')
    }
    return Promise.reject(error)
  }
)

export default request
