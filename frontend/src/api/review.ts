import request from '@/utils/request'
import type { ReviewRequest } from '@/types/review'
import type { PaginatedResponse, ApiResponse, QueryParams } from '@/types/user'

export const reviewApi = {
  getPendingList: (params?: QueryParams) => {
    return request.get<ApiResponse<PaginatedResponse<ReviewRequest>>>('/reviews/pending', { params })
  },

  approve: (reviewId: number, comment?: string) => {
    return request.post<ApiResponse<void>>(`/reviews/${reviewId}/approve?remark=${comment || ''}`)
  },

  reject: (reviewId: number, comment?: string) => {
    return request.post<ApiResponse<void>>(`/reviews/${reviewId}/reject?remark=${comment || ''}`)
  }
}
