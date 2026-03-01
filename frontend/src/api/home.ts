import request from '@/utils/request'
import type { HomeStats } from '@/types/home'
import type { ApiResponse } from '@/types/user'

export const homeApi = {
  getStats: () => {
    return request.get<ApiResponse<HomeStats>>('/home/stats')
  }
}
