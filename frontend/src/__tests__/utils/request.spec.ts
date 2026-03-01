import { describe, it, expect } from 'vitest'
import request from '@/utils/request'

describe('Request Utils', () => {
  it('should create axios instance with correct baseURL', () => {
    expect(request.defaults.baseURL).toBe('/api/v1')
  })

  it('should have correct timeout', () => {
    expect(request.defaults.timeout).toBe(30000)
  })
})
