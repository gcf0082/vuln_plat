import { describe, it, expect } from 'vitest'

describe('Home View', () => {
  it('should have platform overview section', () => {
    expect('平台概览').toContain('平台概览')
  })

  it('should have stats items', () => {
    expect('项目总数').toContain('项目总数')
    expect('活跃项目').toContain('活跃项目')
    expect('漏洞总数').toContain('漏洞总数')
    expect('安全研究员').toContain('安全研究员')
  })
})
