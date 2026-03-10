import axios, { type AxiosInstance, type AxiosRequestConfig } from 'axios'
// import { ElMessage } from 'element-plus'

// Extend AxiosInstance to support interceptor returning response.data
interface CustomInstance extends AxiosInstance {
  (config: AxiosRequestConfig): Promise<any>;
  (url: string, config?: AxiosRequestConfig): Promise<any>;
  get<T = any, R = T, D = any>(url: string, config?: AxiosRequestConfig<D>): Promise<R>;
  delete<T = any, R = T, D = any>(url: string, config?: AxiosRequestConfig<D>): Promise<R>;
  head<T = any, R = T, D = any>(url: string, config?: AxiosRequestConfig<D>): Promise<R>;
  options<T = any, R = T, D = any>(url: string, config?: AxiosRequestConfig<D>): Promise<R>;
  post<T = any, R = T, D = any>(url: string, data?: D, config?: AxiosRequestConfig<D>): Promise<R>;
  put<T = any, R = T, D = any>(url: string, data?: D, config?: AxiosRequestConfig<D>): Promise<R>;
  patch<T = any, R = T, D = any>(url: string, data?: D, config?: AxiosRequestConfig<D>): Promise<R>;
}

const request: CustomInstance = axios.create({
  baseURL: '/api',
  timeout: 5000
}) as any

import { useUserStore } from '../stores/user'

request.interceptors.request.use(
  config => {
    // Add token if needed
    const userStore = useUserStore()
    if (userStore.token) {
        config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    if (response.data instanceof Blob) {
      return response.data
    }
    return response.data
  },
  error => {
    // ElMessage.error(error.message || 'Request Error')
    return Promise.reject(error)
  }
)

export default request
