import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse, AxiosError } from 'axios'
import { message } from 'ant-design-vue'
import router from '@/router'

// 创建 axios 实例
const service: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  }
})

// 请求拦截器
service.interceptors.request.use(
  (config) => {
    // 添加 Token - 优先使用用户 Token，其次使用管理员 Token
    const token = localStorage.getItem('token') || localStorage.getItem('adminToken')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    console.error('Request Error:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response: AxiosResponse) => {
    console.log('响应数据:', response.data)
    const res = response.data

    // 根据业务状态码处理
    if (res.code === 200) {
      return res
    }

    // Token 过期
    if (res.code === 401) {
      message.error('登录已过期，请重新登录')
      localStorage.removeItem('token')
      router.push('/auth/login')
      return Promise.reject(new Error(res.message || '登录已过期'))
    }

    // 其他错误
    message.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error: AxiosError) => {
    console.error('响应错误:', error)
    console.error('错误响应状态:', error.response?.status)
    console.error('错误响应数据:', error.response?.data)
    console.error('错误消息:', error.message)

    if (error.response) {
      const status = error.response.status
      const data = error.response.data
      console.log('Status:', status, 'Data:', data)

      // 检查是否是业务层错误（返回了 Result 对象但 HTTP 状态是 500）
      if (data && typeof data === 'object' && 'code' in data) {
        // 业务层错误，直接显示业务消息
        const errMsg = (data as any).message || '请求失败'
        console.log('业务错误:', errMsg)
        message.error(errMsg)
        return Promise.reject(error)
      }

      switch (status) {
        case 400:
          message.error('请求参数错误')
          break
        case 401:
          message.error('未登录或登录已过期')
          localStorage.removeItem('token')
          router.push('/auth/login')
          break
        case 403:
          message.error('没有权限访问该资源')
          break
        case 404:
          message.error('请求的资源不存在')
          break
        case 500:
          message.error('服务器内部错误: ' + (data as any)?.message || '')
          break
        default:
          message.error('请求失败，请稍后重试')
      }
    } else if (error.request) {
      message.error('网络连接失败，请检查网络')
    } else {
      message.error('请求配置错误: ' + error.message)
    }

    return Promise.reject(error)
  }
)

// 封装请求方法
export const request = {
  get<T = any>(url: string, params?: any, config?: AxiosRequestConfig): Promise<T> {
    return service.get(url, { params, ...config })
  },
  
  post<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
    return service.post(url, data, config)
  },
  
  put<T = any>(url: string, data?: any, config?: AxiosRequestConfig): Promise<T> {
    return service.put(url, data, config)
  },
  
  delete<T = any>(url: string, params?: any, config?: AxiosRequestConfig): Promise<T> {
    return service.delete(url, { params, ...config })
  }
}

export default service
