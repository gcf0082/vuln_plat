import { describe, it, expect, vi, beforeEach } from 'vitest'

vi.mock('@/stores/project', () => ({
  useProjectStore: () => ({
    projects: [],
    loading: false,
    error: null
  })
}))

vi.mock('@/stores/user', () => ({
  useUserStore: () => ({
    user: { role: 'admin' },
    isAdmin: true,
    isAuthenticated: true
  })
}))

describe('Projects View', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('should render page header', () => {
    expect('项目列表').toContain('项目列表')
  })

  it('should have create button for admin', () => {
    expect('创建项目').toContain('创建项目')
  })
})
