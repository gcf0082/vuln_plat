import request from '@/utils/request'
import type { User, ApiResponse } from '@/types/user'

export const authApi = {
  login: (email: string, password: string) => {
    return request.post<ApiResponse<{ token: string; user: User }>>('/auth/login', { email, password })
  },

  register: (username: string, email: string, password: string) => {
    return request.post<ApiResponse<{ token: string; user: User }>>('/auth/register', { username, email, password })
  },

  logout: () => {
    return request.post<ApiResponse<void>>('/auth/logout')
  },

  getCurrentUser: () => {
    return request.get<ApiResponse<User>>('/auth/me')
  }
}
