export interface User {
  id: number
  username: string
  email: string
  avatar?: string
  bio?: string
  role: RoleType
  created_at: string
  last_login_at?: string
}

export type RoleType = 'admin' | 'user' | 'super_admin'

export interface ApiResponse<T> {
  success: boolean
  data?: T
  message?: string
  error?: ApiError
}

export interface ApiError {
  code: string
  message: string
  details?: Array<{
    field: string
    message: string
  }>
}

export interface PaginatedResponse<T> {
  content: T[]
  page: number
  size: number
  total: number
  totalPages: number
  first: boolean
  last: boolean
}

export interface QueryParams {
  page?: number
  size?: number
  sort?: string
  order?: 'asc' | 'desc'
  [key: string]: any
}
