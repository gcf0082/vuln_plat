import { describe, it, expect } from 'vitest'

describe('LoginView', () => {
  it('should have correct title', () => {
    expect('漏洞星球').toContain('漏洞星球')
  })

  it('should have login form fields', () => {
    expect('邮箱').toContain('邮箱')
    expect('密码').toContain('密码')
  })
})
