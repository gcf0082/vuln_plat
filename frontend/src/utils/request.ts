import axios, { type AxiosInstance, type AxiosRequestConfig } from 'axios'
import type { ApiResponse } from '@/types/user'

const request: AxiosInstance = axios.create({
  baseURL: '/api/v1',
  timeout: 30000
})

request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  (response) => {
    return response
  },
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)

export default request

export function apiGet<T>(url: string, config?: AxiosRequestConfig) {
  return request.get<ApiResponse<T>>(url, config)
}

export function apiPost<T>(url: string, data?: any, config?: AxiosRequestConfig) {
  return request.post<ApiResponse<T>>(url, data, config)
}

export function apiPut<T>(url: string, data?: any, config?: AxiosRequestConfig) {
  return request.put<ApiResponse<T>>(url, data, config)
}

export function apiDelete<T>(url: string, config?: AxiosRequestConfig) {
  return request.delete<ApiResponse<T>>(url, config)
}
