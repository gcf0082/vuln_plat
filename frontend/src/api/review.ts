import request from '@/utils/request'
import type { ReviewRequest } from '@/types/review'
import type { PaginatedResponse, ApiResponse, QueryParams } from '@/types/user'

export const reviewApi = {
  getPendingList: (params?: QueryParams) => {
    return request.get<ApiResponse<PaginatedResponse<ReviewRequest>>>('/reviews/pending', { params })
  },

  approve: (vulnerabilityId: number, comment?: string) => {
    return request.post<ApiResponse<void>>(`/vulnerabilities/${vulnerabilityId}/approve`, { comment })
  },

  reject: (vulnerabilityId: number, comment?: string) => {
    return request.post<ApiResponse<void>>(`/vulnerabilities/${vulnerabilityId}/reject`, { comment })
  }
}
