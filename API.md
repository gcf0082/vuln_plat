# 漏洞星球 API 接口清单

**文档版本**: 1.0  
**创建时间**: 2026-03-01  
**API Base URL**: `/api/v1`  
**认证方式**: Bearer Token (JWT) - Demo 阶段暂不实现  
**请求格式**: JSON  
**响应格式**: JSON  

---

## 目录

1. [错误码规范](#错误码规范)
2. [通用参数](#通用参数)
3. [响应格式](#响应格式)
4. [认证模块](#认证模块) - 后续阶段
5. [用户模块](#用户模块) - 后续阶段
6. [项目模块](#项目模块) - ✅ P0
7. [漏洞模块](#漏洞模块) - ✅ P0
8. [审核模块](#审核模块) - ✅ P0
9. [首页统计](#首页统计) - ✅ P0
10. [文件上传](#文件上传) - 后续阶段
11. [用户组模块](#用户组模块) - 后续阶段

---

## 错误码规范

### 错误码格式
```
格式：4 位数字
范围：0001-9999
按模块分段管理
```

### 错误码分类

| 范围 | 模块 | 说明 |
|------|------|------|
| 0001-0099 | 通用错误 | 系统级错误 |
| 0101-0199 | 认证模块 | 登录、注册、Token |
| 0201-0299 | 用户模块 | 用户 CRUD、角色 |
| 0301-0399 | 项目模块 | 项目 CRUD、资产、成员 |
| 0401-0499 | 漏洞模块 | 漏洞 CRUD、草稿、评论 |
| 0501-0599 | 审核模块 | 审核操作 |
| 0601-0699 | 文件上传 | 文件操作 |
| 0701-0799 | 用户组模块 | 用户组 CRUD |

### 详细错误码

#### 通用错误（0001-0099）
| 错误码 | 描述 | HTTP 状态码 |
|--------|------|-------------|
| 0001 | 请求参数无效 | 400 |
| 0002 | 未授权访问 | 401 |
| 0003 | 禁止访问 | 403 |
| 0004 | 资源不存在 | 404 |
| 0005 | 服务器内部错误 | 500 |
| 0006 | 请求方法不允许 | 405 |
| 0007 | 数据格式错误 | 400 |

#### 认证模块（0101-0199）
| 错误码 | 描述 | HTTP 状态码 |
|--------|------|-------------|
| 0101 | 用户未登录 | 401 |
| 0102 | Token 无效或过期 | 401 |
| 0103 | 用户名或密码错误 | 401 |
| 0104 | 用户已被禁用 | 403 |
| 0105 | 邮箱已被注册 | 409 |
| 0106 | 用户名已存在 | 409 |

#### 用户模块（0201-0299）
| 错误码 | 描述 | HTTP 状态码 |
|--------|------|-------------|
| 0201 | 用户不存在 | 404 |
| 0202 | 邮箱已被注册 | 409 |
| 0203 | 用户名已存在 | 409 |
| 0204 | 原密码错误 | 400 |
| 0205 | 用户角色无效 | 400 |

#### 项目模块（0301-0399）
| 错误码 | 描述 | HTTP 状态码 |
|--------|------|-------------|
| 0301 | 项目不存在 | 404 |
| 0302 | 项目 slug 已存在 | 409 |
| 0303 | 无项目访问权限 | 403 |
| 0304 | 项目名称已存在 | 409 |
| 0305 | 项目状态不允许此操作 | 400 |

#### 漏洞模块（0401-0499）
| 错误码 | 描述 | HTTP 状态码 |
|--------|------|-------------|
| 0401 | 漏洞不存在 | 404 |
| 0402 | 无漏洞访问权限 | 403 |
| 0403 | 漏洞状态不允许此操作 | 400 |
| 0404 | 草稿数量已达上限 | 400 |
| 0405 | 漏洞标题不能为空 | 400 |
| 0406 | 漏洞描述不能为空 | 400 |
| 0407 | 严重等级无效 | 400 |
| 0408 | 漏洞类型无效 | 400 |

#### 审核模块（0501-0599）
| 错误码 | 描述 | HTTP 状态码 |
|--------|------|-------------|
| 0501 | 无审核权限 | 403 |
| 0502 | 漏洞不在待审核状态 | 400 |
| 0503 | 审核意见不能为空 | 400 |
| 0504 | 审核操作无效 | 400 |

#### 文件上传（0601-0699）
| 错误码 | 描述 | HTTP 状态码 |
|--------|------|-------------|
| 0601 | 文件类型不允许 | 400 |
| 0602 | 文件大小超出限制 | 400 |
| 0603 | 文件上传失败 | 500 |
| 0604 | 文件不存在 | 404 |

#### 用户组模块（0701-0799）
| 错误码 | 描述 | HTTP 状态码 |
|--------|------|-------------|
| 0701 | 用户组不存在 | 404 |
| 0702 | 用户组名称已存在 | 409 |
| 0703 | 用户已在组内 | 409 |
| 0704 | 用户不在组内 | 400 |

---

## 通用参数

### 分页参数（所有列表接口）
| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | integer | 否 | 1 | 页码，从 1 开始 |
| page_size | integer | 否 | 20 | 每页数量，范围：1-100 |
| sort | string | 否 | created_at | 排序字段 |
| order | string | 否 | desc | 排序方向：asc/desc |

**示例**:
```
GET /api/v1/projects?page=1&page_size=20&sort=created_at&order=desc
GET /api/v1/vulnerabilities?page=1&page_size=20&severity=critical&status=confirmed
```

### 通用筛选参数
| 参数 | 类型 | 说明 |
|------|------|------|
| search | string | 关键词搜索 |
| status | string | 状态筛选 |
| severity | string | 严重等级筛选 |
| type | string | 类型筛选 |
| start_date | string | 开始日期（ISO8601） |
| end_date | string | 结束日期（ISO8601） |

---

## 响应格式

### 成功响应
```json
{
  "success": true,
  "data": {
    // 业务数据
  },
  "message": "操作成功"
}
```

### 分页响应
```json
{
  "success": true,
  "data": [
    // 数据列表
  ],
  "pagination": {
    "page": 1,
    "page_size": 20,
    "total": 100,
    "total_pages": 5
  }
}
```

### 错误响应
```json
{
  "success": false,
  "error": {
    "code": "0401",
    "message": "漏洞不存在"
  }
}
```

### 验证错误响应
```json
{
  "success": false,
  "error": {
    "code": "0001",
    "message": "请求参数验证失败",
    "details": [
      {
        "field": "title",
        "message": "标题不能为空"
      },
      {
        "field": "email",
        "message": "邮箱格式不正确"
      }
    ]
  }
}
```

---

## 认证模块 🔒

**状态**: 后续阶段实现（Demo 阶段开放访问）

| 方法 | 路径 | 描述 | 请求体 | 响应 | 错误码 |
|------|------|------|--------|------|--------|
| POST | /auth/register | 用户注册 | RegisterRequest | User | 0105,0106 |
| POST | /auth/login | 用户登录 | LoginRequest | Token | 0103,0104 |
| POST | /auth/logout | 用户登出 | - | - | - |
| POST | /auth/refresh | 刷新 Token | refresh_token | Token | 0102 |
| GET | /auth/me | 当前用户信息 | - | User | 0101 |

### 请求/响应示例

#### 用户注册
```json
// POST /auth/register
{
  "email": "user@example.com",
  "password": "SecurePass123",
  "username": "security_researcher"
}

// Response
{
  "success": true,
  "data": {
    "id": 1,
    "email": "user@example.com",
    "username": "security_researcher",
    "role": "user",
    "created_at": "2026-03-01T10:00:00Z"
  }
}
```

#### 用户登录
```json
// POST /auth/login
{
  "email": "user@example.com",
  "password": "SecurePass123"
}

// Response
{
  "success": true,
  "data": {
    "access_token": "eyJhbGciOiJIUzI1NiIs...",
    "refresh_token": "eyJhbGciOiJIUzI1NiIs...",
    "expires_in": 86400
  }
}
```

---

## 用户模块 👤

**状态**: 后续阶段实现

| 方法 | 路径 | 描述 | 请求体 | 响应 | 错误码 |
|------|------|------|--------|------|--------|
| GET | /users | 用户列表（分页） | - | User[] | - |
| POST | /users | 创建用户 | CreateUserRequest | User | 0202,0203 |
| GET | /users/:id | 用户详情 | - | User | 0201 |
| PUT | /users/:id | 更新用户 | UpdateUserRequest | User | 0201,0202,0203 |
| DELETE | /users/:id | 删除用户（软删除） | - | - | 0201 |
| PUT | /users/:id/role | 修改用户角色 | RoleRequest | User | 0201,0205 |
| PUT | /users/:id/password | 修改密码 | PasswordRequest | - | 0201,0204 |
| GET | /users/stats | 用户统计 | - | UserStats | - |

### 请求/响应示例

#### 用户列表
```
GET /api/v1/users?page=1&page_size=20&sort=created_at&order=desc
```

```json
// Response
{
  "success": true,
  "data": [
    {
      "id": 1,
      "username": "security_researcher",
      "email": "user@example.com",
      "role": "user",
      "created_at": "2026-03-01T10:00:00Z"
    }
  ],
  "pagination": {
    "page": 1,
    "page_size": 20,
    "total": 50,
    "total_pages": 3
  }
}
```

#### 修改密码
```json
// PUT /api/v1/users/1/password
{
  "old_password": "OldPass123",
  "new_password": "NewPass456"
}
```

#### 用户统计
```json
// GET /api/v1/users/stats
{
  "success": true,
  "data": {
    "total_users": 150,
    "active_users": 120,
    "new_users_this_month": 25,
    "role_distribution": {
      "super_admin": 1,
      "admin": 5,
      "user": 144
    }
  }
}
```

---

## 项目模块 📁 ✅

**状态**: P0 优先级 - Demo 阶段核心

| 方法 | 路径 | 描述 | 请求体 | 响应 | 错误码 |
|------|------|------|--------|------|--------|
| GET | /projects | 项目列表（分页、搜索、筛选） | - | Project[] | - |
| POST | /projects | 创建项目 | CreateProjectRequest | Project | 0302,0304 |
| GET | /projects/:id | 项目详情 | - | Project | 0301 |
| PUT | /projects/:id | 更新项目 | UpdateProjectRequest | Project | 0301,0302,0304 |
| DELETE | /projects/:id | 删除项目（软删除） | - | - | 0301 |
| GET | /projects/:id/scopes | 资产范围列表 | - | Scope[] | 0301 |
| POST | /projects/:id/scopes | 添加资产范围 | CreateScopeRequest | Scope | 0301 |
| DELETE | /projects/:id/scopes/:scopeId | 删除资产范围 | - | - | 0301 |
| GET | /projects/:id/members | 项目成员列表 | - | Member[] | 0301 |
| POST | /projects/:id/members | 添加项目成员 | AddMemberRequest | Member | 0301,0303 |
| DELETE | /projects/:id/members/:userId | 移除项目成员 | - | - | 0301 |
| GET | /projects/stats | 项目统计 | - | ProjectStats | - |

### 请求/响应示例

#### 创建项目
```json
// POST /api/v1/projects
{
  "name": "Example Corp Bug Bounty",
  "slug": "example-corp",
  "description": "Example Corp 漏洞众测计划",
  "project_type": "public",
  "visibility": "global",
  "disclosure_policy": "全披露政策说明...",
  "rules": "禁止测试的行为..."
}

// Response
{
  "success": true,
  "data": {
    "id": 1,
    "name": "Example Corp Bug Bounty",
    "slug": "example-corp",
    "description": "Example Corp 漏洞众测计划",
    "project_type": "public",
    "visibility": "global",
    "status": "active",
    "created_by": 1,
    "created_at": "2026-03-01T10:00:00Z"
  }
}
```

#### 项目列表（带筛选）
```
GET /api/v1/projects?page=1&page_size=20&status=active&project_type=public&search=example
```

```json
// Response
{
  "success": true,
  "data": [...],
  "pagination": {
    "page": 1,
    "page_size": 20,
    "total": 15,
    "total_pages": 1
  }
}
```

#### 添加资产范围
```json
// POST /api/v1/projects/1/scopes
{
  "scope_type": "domain",
  "scope_value": "*.example.com"
}

// Response
{
  "success": true,
  "data": {
    "id": 1,
    "project_id": 1,
    "scope_type": "domain",
    "scope_value": "*.example.com",
    "is_active": true,
    "created_at": "2026-03-01T10:00:00Z"
  }
}
```

#### 项目统计
```json
// GET /api/v1/projects/stats
{
  "success": true,
  "data": {
    "total_projects": 25,
    "active_projects": 18,
    "public_projects": 15,
    "private_projects": 10,
    "total_vulnerabilities": 350,
    "total_members": 120
  }
}
```

---

## 漏洞模块 🐛 ✅

**状态**: P0 优先级 - Demo 阶段核心

| 方法 | 路径 | 描述 | 请求体 | 响应 | 错误码 |
|------|------|------|--------|------|--------|
| GET | /vulnerabilities | 漏洞列表（分页、筛选、排序） | - | Vulnerability[] | - |
| POST | /vulnerabilities | 提交漏洞 | CreateVulnerabilityRequest | Vulnerability | 0301,0405,0406,0407,0408 |
| GET | /vulnerabilities/:id | 漏洞详情 | - | Vulnerability | 0401,0402 |
| PUT | /vulnerabilities/:id | 更新漏洞 | UpdateVulnerabilityRequest | Vulnerability | 0401,0402,0403 |
| DELETE | /vulnerabilities/:id | 删除漏洞（软删除） | - | - | 0401 |
| GET | /vulnerabilities/stats | 漏洞统计 | - | VulnerabilityStats | - |
| GET | /vulnerabilities/:id/history | 漏洞状态历史 | - | StatusHistory[] | 0401 |
| GET | /vulnerabilities/:id/comments | 漏洞评论列表 | - | Comment[] | 0401 |
| POST | /vulnerabilities/:id/comments | 添加评论 | CreateCommentRequest | Comment | 0401 |
| PUT | /vulnerabilities/:id/featured | 标记/取消精品 | - | Vulnerability | 0401 |

### 草稿接口

| 方法 | 路径 | 描述 | 请求体 | 响应 | 错误码 |
|------|------|------|--------|------|--------|
| GET | /vulnerabilities/drafts | 草稿列表 | - | Draft[] | - |
| POST | /vulnerabilities/drafts | 创建/更新草稿 | CreateDraftRequest | Draft | 0404 |
| GET | /vulnerabilities/drafts/:id | 草稿详情 | - | Draft | 0401 |
| DELETE | /vulnerabilities/drafts/:id | 删除草稿 | - | - | - |

### 请求/响应示例

#### 提交漏洞
```json
// POST /api/v1/vulnerabilities
{
  "title": "SQL 注入漏洞 in /api/login",
  "description": "在登录接口发现 SQL 注入漏洞...",
  "vulnerability_type": "sql_injection",
  "severity": "high",
  "cvss_score": 7.5,
  "cvss_vector": "AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:N/A:N",
  "project_id": 1,
  "impact": "可导致数据库数据泄露",
  "steps_to_reproduce": "1. 访问 /api/login\n2. 输入 payload...",
  "remediation": "使用参数化查询..."
}

// Response
{
  "success": true,
  "data": {
    "id": 1,
    "title": "SQL 注入漏洞 in /api/login",
    "description": "在登录接口发现 SQL 注入漏洞...",
    "vulnerability_type": "sql_injection",
    "severity": "high",
    "cvss_score": 7.5,
    "cvss_vector": "AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:N/A:N",
    "status": "new",
    "project_id": 1,
    "reporter_id": 1,
    "created_at": "2026-03-01T10:00:00Z"
  }
}
```

#### 漏洞列表（带筛选）
```
GET /api/v1/vulnerabilities?page=1&page_size=20&project_id=1&severity=high&status=new&sort=created_at&order=desc
```

```json
// Response
{
  "success": true,
  "data": [...],
  "pagination": {
    "page": 1,
    "page_size": 20,
    "total": 45,
    "total_pages": 3
  }
}
```

#### 漏洞统计
```json
// GET /api/v1/vulnerabilities/stats
{
  "success": true,
  "data": {
    "total": 350,
    "by_severity": {
      "critical": 10,
      "high": 50,
      "medium": 150,
      "low": 100,
      "info": 40
    },
    "by_status": {
      "new": 30,
      "pending_review": 50,
      "reviewing": 20,
      "confirmed": 200,
      "rejected": 50
    },
    "by_type": {
      "sql_injection": 80,
      "xss": 100,
      "csrf": 30,
      "other": 140
    }
  }
}
```

#### 保存草稿
```json
// POST /api/v1/vulnerabilities/drafts
{
  "title": "未完成的漏洞报告",
  "description": "正在编辑...",
  "project_id": 1
}

// Response
{
  "success": true,
  "data": {
    "id": 1,
    "title": "未完成的漏洞报告",
    "updated_at": "2026-03-01T10:00:00Z"
  }
}
```

---

## 审核模块 🔍 ✅

**状态**: P0 优先级 - Demo 阶段核心

| 方法 | 路径 | 描述 | 请求体 | 响应 | 错误码 |
|------|------|------|--------|------|--------|
| GET | /reviews | 待审核漏洞列表 | - | Vulnerability[] | - |
| POST | /reviews/:id/approve | 通过漏洞 | ApproveRequest | Vulnerability | 0501,0502 |
| POST | /reviews/:id/reject | 拒绝漏洞 | RejectRequest | Vulnerability | 0501,0502,0503 |
| PUT | /vulnerabilities/:id/resubmit | 重新提交漏洞 | ResubmitRequest | Vulnerability | 0401,0403,0504 |
| POST | /reviews/:id/assign | 分配审核员 | AssignRequest | - | 0501 |

### 请求/响应示例

#### 待审核漏洞列表
```
GET /api/v1/reviews?page=1&page_size=20&status=pending_review
```

```json
// Response
{
  "success": true,
  "data": [
    {
      "id": 1,
      "title": "SQL 注入漏洞",
      "severity": "high",
      "status": "pending_review",
      "project_id": 1,
      "reporter_id": 2,
      "created_at": "2026-03-01T10:00:00Z"
    }
  ],
  "pagination": {
    "page": 1,
    "page_size": 20,
    "total": 15,
    "total_pages": 1
  }
}
```

#### 通过漏洞
```json
// POST /api/v1/reviews/1/approve
{
  "comment": "漏洞确认有效，感谢报告！"
}

// Response
{
  "success": true,
  "data": {
    "id": 1,
    "status": "confirmed",
    "updated_at": "2026-03-01T10:00:00Z"
  }
}
```

#### 拒绝漏洞
```json
// POST /api/v1/reviews/1/reject
{
  "rejected_reason": "该问题不在本项目范围内"
}

// Response
{
  "success": true,
  "data": {
    "id": 1,
    "status": "rejected",
    "rejected_reason": "该问题不在本项目范围内",
    "updated_at": "2026-03-01T10:00:00Z"
  }
}
```

#### 重新提交漏洞
```json
// PUT /api/v1/vulnerabilities/1/resubmit
{
  "description": "已修改描述，补充了更多信息...",
  "steps_to_reproduce": "更新后的复现步骤..."
}

// Response
{
  "success": true,
  "data": {
    "id": 1,
    "status": "pending_review",
    "updated_at": "2026-03-01T10:00:00Z"
  }
}
```

---

## 首页统计 📊 ✅

**状态**: P0 优先级 - Demo 阶段核心

| 方法 | 路径 | 描述 | 请求体 | 响应 | 错误码 |
|------|------|------|--------|------|--------|
| GET | /home/stats | 首页聚合统计 | - | HomeStats | - |
| GET | /vulnerabilities/latest | 最新漏洞列表 | - | Vulnerability[] | - |
| GET | /vulnerabilities/featured | 精品漏洞列表 | - | Vulnerability[] | - |

### 请求/响应示例

#### 首页聚合统计
```json
// GET /api/v1/home/stats
{
  "success": true,
  "data": {
    "total_vulnerabilities": 350,
    "total_projects": 25,
    "total_users": 150,
    "confirmed_vulnerabilities": 200,
    "featured_vulnerabilities": 30,
    "recent_activity": {
      "new_vulnerabilities_today": 5,
      "new_vulnerabilities_this_week": 25,
      "new_vulnerabilities_this_month": 80
    }
  }
}
```

#### 最新漏洞列表
```
GET /api/v1/vulnerabilities/latest?page=1&page_size=10
```

```json
// Response
{
  "success": true,
  "data": [
    {
      "id": 10,
      "title": "XSS 漏洞 in /search",
      "severity": "medium",
      "project_name": "Example Corp",
      "reporter": "researcher1",
      "created_at": "2026-03-01T12:00:00Z"
    }
  ],
  "pagination": {
    "page": 1,
    "page_size": 10,
    "total": 50,
    "total_pages": 5
  }
}
```

#### 精品漏洞列表
```
GET /api/v1/vulnerabilities/featured?page=1&page_size=10
```

---

## 文件上传 📎

**状态**: 后续阶段实现

| 方法 | 路径 | 描述 | 请求体 | 响应 | 错误码 |
|------|------|------|--------|------|--------|
| POST | /uploads | 单文件上传 | multipart/form-data | UploadResponse | 0601,0602,0603 |
| POST | /uploads/batch | 多文件批量上传 | multipart/form-data | UploadResponse[] | 0601,0602,0603 |
| DELETE | /uploads/:id | 删除附件 | - | - | 0604 |

### 请求/响应示例

#### 单文件上传
```
POST /api/v1/uploads
Content-Type: multipart/form-data

file: [binary data]
```

```json
// Response
{
  "success": true,
  "data": {
    "id": 1,
    "file_name": "screenshot.png",
    "file_path": "/uploads/vulnerabilities/2026/03/uuid-xxx.png",
    "file_type": "image/png",
    "file_size": 102400,
    "created_at": "2026-03-01T10:00:00Z"
  }
}
```

---

## 用户组模块 👥

**状态**: 后续阶段实现

| 方法 | 路径 | 描述 | 请求体 | 响应 | 错误码 |
|------|------|------|--------|------|--------|
| GET | /user-groups | 用户组列表 | - | UserGroup[] | - |
| POST | /user-groups | 创建用户组 | CreateGroupRequest | UserGroup | 0702 |
| GET | /user-groups/:id | 用户组详情 | - | UserGroup | 0701 |
| PUT | /user-groups/:id | 更新用户组 | UpdateGroupRequest | UserGroup | 0701,0702 |
| DELETE | /user-groups/:id | 删除用户组 | - | - | 0701 |
| GET | /user-groups/:id/members | 组成员列表 | - | Member[] | 0701 |
| POST | /user-groups/:id/members | 添加成员 | AddMemberRequest | Member | 0701,0703 |
| DELETE | /user-groups/:id/members/:userId | 移除成员 | - | - | 0701,0704 |
| GET | /user-groups/:id/projects | 关联项目列表 | - | Project[] | 0701 |
| POST | /user-groups/:id/projects | 关联项目 | AssignProjectRequest | - | 0701 |

---

## 附录

### A. 严重等级枚举
```json
{
  "critical": "严重 (9.0-10.0)",
  "high": "高危 (7.0-8.9)",
  "medium": "中危 (4.0-6.9)",
  "low": "低危 (0.1-3.9)",
  "info": "信息 (0.0)"
}
```

### B. 漏洞类型枚举
```json
{
  "sql_injection": "SQL 注入",
  "xss": "跨站脚本 (XSS)",
  "csrf": "跨站请求伪造 (CSRF)",
  "ssrf": "服务端请求伪造 (SSRF)",
  "command_injection": "命令注入",
  "path_traversal": "路径遍历",
  "file_upload": "文件上传",
  "auth_bypass": "身份认证绕过",
  "info_disclosure": "敏感信息泄露",
  "brute_force": "暴力破解",
  "access_control": "越权访问",
  "crypto_issue": "加密问题",
  "dependency": "第三方依赖漏洞",
  "other": "其他"
}
```

### C. 项目状态枚举
```json
{
  "draft": "草稿",
  "active": "活跃",
  "paused": "暂停",
  "ended": "已结束"
}
```

### D. 漏洞状态枚举
```json
{
  "new": "新建",
  "pending_review": "待审核",
  "reviewing": "审核中",
  "confirmed": "已确认",
  "rejected": "已拒绝",
  "resubmitted": "重新提交"
}
```

### E. 项目类型枚举
```json
{
  "public": "公开项目",
  "private": "私有项目"
}
```

### F. 可见性枚举
```json
{
  "global": "全局可见",
  "private": "项目内可见"
}
```

---

*文档版本：1.0*  
*最后更新：2026-03-01*
