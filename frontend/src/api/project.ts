import request from '@/utils/request'
import type { Project, CreateProjectRequest, UpdateProjectRequest } from '@/types/project'
import type { PaginatedResponse, ApiResponse, QueryParams } from '@/types/user'

export const projectApi = {
  list: (params?: QueryParams) => {
    return request.get<ApiResponse<PaginatedResponse<Project>>>('/projects', { params })
  },

  getById: (id: number) => {
    return request.get<ApiResponse<Project>>(`/projects/${id}`)
  },

  create: (data: CreateProjectRequest) => {
    return request.post<ApiResponse<Project>>('/projects', data)
  },

  update: (id: number, data: UpdateProjectRequest) => {
    return request.put<ApiResponse<Project>>(`/projects/${id}`, data)
  },

  delete: (id: number) => {
    return request.delete<ApiResponse<void>>(`/projects/${id}`)
  }
}
