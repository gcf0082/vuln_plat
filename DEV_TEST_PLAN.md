# 漏洞星球 开发测试规划

## 项目信息

- **项目名称**: 漏洞星球 (VulnPlanet)
- **技术栈**: Vue 3 + Spring Boot + H2 + JWT
- **测试框架**: JUnit 5 + Mockito (后端) / Vitest + Vue Test Utils (前端)
- **开发模式**: Red-Green TDD (先写测试，再写实现)
- **开发顺序**: 后端优先，前端在后端验证完成后开始
- **开发阶段**: Demo先行(无认证鉴权) → 认证鉴权完善
- **创建时间**: 2026-03-01

---

## 测试覆盖率目标

### 后端覆盖率要求
```yaml
整体目标:
  - 行覆盖率: ≥80%
  - 分支覆盖率: ≥70%

关键模块要求:
  - 认证模块: 100%
  - 权限控制: 100%
  - 漏洞审核: 100%
  - 漏洞可见性: 100%
```

### 前端覆盖率要求
```yaml
组件测试:
  - 所有公共组件必须测试
  - 表单组件需测试验证逻辑

视图测试:
  - 核心页面: 登录、漏洞提交、漏洞审核、项目管理

E2E测试:
  - 完整业务流程测试
```

### 测试不通过禁止合并代码

---

## 开发原则

### 开发阶段划分

```
┌─────────────────────────────────────────────────────────────┐
│                      Demo 阶段 (优先)                        │
├─────────────────────────────────────────────────────────────┤
│  目标: 快速搭建系统架构，验证核心业务流程                      │
│  不包含: 认证、鉴权、安全相关功能                              │
│  包含: 用户、用户组、项目、漏洞、审核等核心业务模块             │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                    认证鉴权阶段 (Demo完成后)                  │
├─────────────────────────────────────────────────────────────┤
│  目标: 加入用户认证和权限控制                                 │
│  包含: Spring Security + JWT、登录/注册、角色权限控制         │
└─────────────────────────────────────────────────────────────┘
```

### Demo 阶段说明

Demo 阶段**不实现**以下功能，全部接口开放访问：
- 用户登录认证
- 角色权限控制
- JWT Token 验证
- 接口安全保护

Demo 阶段**专注**以下功能：
- 核心业务逻辑
- 数据库设计验证
- 前后端交互流程
- 页面功能实现

### TDD 开发流程 (必须遵守)

```
┌─────────────────────────────────────────────────────────────┐
│                    Red-Green-Refactor                        │
├─────────────────────────────────────────────────────────────┤
│  1. Red:   先编写失败的测试用例                               │
│  2. Green: 编写最少代码使测试通过                             │
│  3. Refactor: 重构代码，确保测试仍然通过                      │
│  4. Repeat: 对每个小功能重复以上步骤                          │
└─────────────────────────────────────────────────────────────┘
```

### 模块开发顺序

```
═══════════════════════════════════════════════════════════════
                    Demo 阶段开发顺序
═══════════════════════════════════════════════════════════════

后端开发 (按依赖关系排序)
───────────────────────────────────────────────────────────────
1. 项目初始化
   └── 搭建基础框架，验证环境

2. 用户模块 ★ 基础模块，其他模块都依赖用户
   ├── User 实体
   ├── Role 实体 (仅数据，不做权限控制)
   ├── UserRepository
   ├── UserService (CRUD，无认证)
   └── UserController

3. 项目模块 ★ 漏洞必须属于某个项目
   ├── Project 实体
   ├── ProjectScope 实体
   ├── ProjectMember 实体
   ├── ProjectRepository
   ├── ProjectService
   └── ProjectController

4. 漏洞模块 ★ 核心业务
   ├── Vulnerability 实体
   ├── VulnerabilityDraft 实体
   ├── VulnerabilityAttachment 实体
   ├── VulnerabilityRepository
   ├── VulnerabilityService (含状态流转)
   └── VulnerabilityController

5. 审核模块 ★ 依赖漏洞
   ├── VulnerabilityStatusHistory 实体
   ├── VulnerabilityComment 实体
   ├── ReviewService
   └── ReviewController

6. 用户组模块 ★ 可选，管理功能
   ├── UserGroup 实体
   ├── UserGroupMember 实体
   ├── UserGroupProject 实体
   ├── UserGroupService
   └── UserGroupController

   └──► 后端集成测试通过
───────────────────────────────────────────────────────────────

前端开发
───────────────────────────────────────────────────────────────
1. 项目初始化
   └── Vue3 + Vite + Element Plus

2. 基础设施
   ├── 路由配置
   ├── API 封装 (Axios)
   └── 状态管理 (Pinia)

3. 项目列表/详情 ★ 需要先看到项目
   ├── 项目列表页
   └── 项目详情页

4. 漏洞列表/详情/提交 ★ 核心功能
   ├── 漏洞广场
   ├── 漏洞详情页
   ├── 漏洞提交页
   └── 草稿功能

5. 我的漏洞 ★ 用户视角
   └── 我的漏洞列表

6. 后台管理 ★ 管理员功能
   ├── 用户管理
   ├── 项目管理
   ├── 漏洞审核
   └── 精品漏洞

   └──► 前端集成测试通过
───────────────────────────────────────────────────────────────

端到端测试验证
───────────────────────────────────────────────────────────────

═══════════════════════════════════════════════════════════════
                  认证鉴权阶段 (Demo完成后)
═══════════════════════════════════════════════════════════════
1. 添加 Spring Security + JWT 依赖
2. 实现登录/注册 API
3. 实现 JWT Filter
4. 实现角色权限控制
5. 前端添加登录页和路由守卫
6. 安全测试验证
```

**顺序设计理由**：
- 用户模块优先 - 所有业务都需要用户
- 项目模块次之 - 漏洞必须关联项目
- 漏洞模块核心 - 平台的核心业务
- 审核模块在后 - 依赖漏洞状态流转
- 用户组最后 - 可选的管理功能

### 每个小功能的开发步骤

```
1. 【Red】编写测试用例
   - 测试命名: test_[方法名]_[场景]_[预期结果]
   - 运行测试，确认失败 (Red)

2. 【Green】编写实现代码
   - 编写最少代码使测试通过
   - 运行测试，确认通过 (Green)

3. 【Refactor】重构优化
   - 优化代码结构
   - 运行测试，确认仍然通过

4. 【Verify】验证完成
   - 运行该模块所有测试
   - 确认全部通过后进入下一个小功能
```

---

## 阶段一：项目初始化

### 1.1 后端初始化 (Demo阶段)

```
任务:
[ ] 1. 创建 Spring Boot 项目，添加依赖:
    - Spring Web
    - Spring Data JPA
    - H2 Driver
    - Lombok
    - Spring Boot Starter Test
[ ] 2. 配置 application.yml
[ ] 3. 配置 JPA + H2 (自动建表)
注: Demo阶段不添加 Spring Security 和 JWT
```

### 1.2 前端初始化

```
任务:
[ ] 1. 创建 Vue 3 + Vite 项目
[ ] 2. 添加依赖:
    - Vue Router
    - Pinia (状态管理)
    - Element Plus
    - Axios
    - Vitest
    - Vue Test Utils
[ ] 3. 配置路由 + 状态管理
[ ] 4. 配置 Element Plus
```

---

## 阶段二：用户模块 (基础模块)

### 2.1 User 实体

```
Red (测试):
[ ] test_user_entity_creation - 测试用户实体创建
[ ] test_user_entity_fields - 测试用户字段映射

Green (实现):
[ ] 创建 User 实体类
[ ] 添加 JPA 注解
```

### 2.2 Role 实体

```
Red (测试):
[ ] test_role_entity_creation - 测试角色实体

Green (实现):
[ ] 创建 Role 实体类
[ ] 预置数据: super_admin, admin, user (仅数据，不做权限控制)
```

### 2.3 UserRepository

```
Red (测试):
[ ] test_find_by_email - 测试邮箱查询
[ ] test_find_by_username - 测试用户名查询
[ ] test_find_by_role - 测试按角色查询

Green (实现):
[ ] 扩展 JpaRepository
[ ] 添加自定义查询方法
```

### 2.4 UserService

```
Red (测试):
[ ] test_create_user - 测试创建用户
[ ] test_update_user - 测试更新用户
[ ] test_delete_user - 测试删除用户
[ ] test_get_user_by_id - 测试获取用户
[ ] test_list_users - 测试用户列表
[ ] test_duplicate_email - 测试重复邮箱

错误码测试:
[ ] test_create_user_duplicate_email_returns_USER_002 - 测试重复邮箱返回正确错误码
[ ] test_get_user_not_found_returns_USER_001 - 测试用户不存在返回正确错误码

Green (实现):
[ ] 实现 UserService (CRUD，无认证)
[ ] 实现错误码枚举类
```

### 2.5 UserController

```
Red (测试):
[ ] test_create_user_api - 测试创建用户接口
[ ] test_get_user_api - 测试获取用户接口
[ ] test_list_users_api - 测试用户列表接口
[ ] test_update_user_api - 测试更新用户接口
[ ] test_delete_user_api - 测试删除用户接口

Green (实现):
[ ] 实现 UserController
```

---

## 阶段三：项目模块 (漏洞必须属于项目)

### 3.1 Project 实体

```
Red (测试):
[ ] test_project_creation - 测试项目创建
[ ] test_project_fields - 测试项目字段

Green (实现):
[ ] 创建 Project 实体
[ ] 创建 ProjectScope 实体
[ ] 创建 ProjectMember 实体
```

### 3.2 ProjectRepository

```
Red (测试):
[ ] test_find_by_status - 测试按状态查询
[ ] test_find_public_projects - 测试查询公开项目

Green (实现):
[ ] 实现 ProjectRepository
[ ] 实现关联查询
```

### 3.3 ProjectService

```
Red (测试):
[ ] test_create_project - 测试创建项目
[ ] test_update_project - 测试更新项目
[ ] test_delete_project - 测试删除项目
[ ] test_add_scope - 测试添加资产范围
[ ] test_add_member - 测试添加成员
[ ] test_list_projects - 测试项目列表

错误码测试:
[ ] test_create_project_duplicate_slug_returns_PROJ_002 - 测试重复 slug 返回正确错误码
[ ] test_get_project_not_found_returns_PROJ_001 - 测试项目不存在返回正确错误码

Green (实现):
[ ] 实现 ProjectService
```

### 3.4 ProjectController

```
Red (测试):
[ ] test_create_project_api - 测试创建项目接口
[ ] test_get_project_api - 测试获取项目接口
[ ] test_list_projects_api - 测试项目列表接口
[ ] test_update_project_api - 测试更新项目接口
[ ] test_delete_project_api - 测试删除项目接口

Green (实现):
[ ] 实现 ProjectController
```

---

## 阶段四：漏洞模块 (核心业务)

### 4.1 Vulnerability 实体

```
Red (测试):
[ ] test_vulnerability_creation - 测试漏洞创建
[ ] test_vulnerability_status - 测试漏洞状态
[ ] test_vulnerability_fields - 测试漏洞字段

Green (实现):
[ ] 创建 Vulnerability 实体
[ ] 创建 VulnerabilityDraft 实体
[ ] 创建 VulnerabilityAttachment 实体
```

### 4.2 VulnerabilityRepository

```
Red (测试):
[ ] test_find_by_project - 测试按项目查询
[ ] test_find_by_status - 测试按状态查询
[ ] test_find_by_severity - 测试按严重等级查询

Green (实现):
[ ] 实现 VulnerabilityRepository
```

### 4.3 VulnerabilityService

```
Red (测试):
[ ] test_submit_vulnerability - 测试提交漏洞
[ ] test_update_vulnerability - 测试更新漏洞
[ ] test_delete_vulnerability - 测试删除漏洞 (软删除)
[ ] test_list_vulnerabilities - 测试漏洞列表
[ ] test_get_vulnerability - 测试获取漏洞详情

可见性测试 (重要):
[ ] test_visibility_global_project_all_users - 测试全局可见项目所有用户可见
[ ] test_visibility_private_project_member - 测试私有项目成员可见
[ ] test_visibility_private_project_non_member - 测试私有项目非成员不可见
[ ] test_visibility_reporter_own_vulnerability - 测试提交者始终可见自己的漏洞
[ ] test_visibility_admin_can_see_all - 测试管理员可查看所管理项目的所有漏洞

软删除测试:
[ ] test_delete_vulnerability_sets_deleted_at - 测试删除漏洞设置 deleted_at
[ ] test_list_vulnerabilities_excludes_deleted - 测试列表不包含已删除漏洞
[ ] test_get_deleted_vulnerability_returns_not_found - 测试获取已删除漏洞返回 404

CVSS 测试:
[ ] test_cvss_optional_field - 测试 CVSS 为可选字段
[ ] test_cvss_score_range - 测试 CVSS 分数范围验证

错误码测试:
[ ] test_get_vulnerability_not_found_returns_VULN_001 - 测试漏洞不存在返回正确错误码
[ ] test_no_permission_returns_VULN_002 - 测试无权限返回正确错误码

Green (实现):
[ ] 实现漏洞 CRUD
[ ] 实现状态流转
[ ] 实现可见性权限检查
[ ] 实现软删除逻辑
```
Red (测试):
[ ] test_submit_vulnerability - 测试提交漏洞
[ ] test_update_vulnerability - 测试更新漏洞
[ ] test_delete_vulnerability - 测试删除漏洞
[ ] test_list_vulnerabilities - 测试漏洞列表
[ ] test_get_vulnerability - 测试获取漏洞详情

可见性测试 (重要):
[ ] test_visibility_global_project_all_users - 测试全局可见项目所有用户可见
[ ] test_visibility_private_project_member - 测试私有项目成员可见
[ ] test_visibility_private_project_non_member - 测试私有项目非成员不可见
[ ] test_visibility_reporter_own_vulnerability - 测试提交者始终可见自己的漏洞
[ ] test_visibility_admin_can_see_all - 测试管理员可查看所管理项目的所有漏洞

CVSS 测试:
[ ] test_cvss_optional_field - 测试CVSS为可选字段
[ ] test_cvss_score_range - 测试CVSS分数范围验证

Green (实现):
[ ] 实现漏洞 CRUD
[ ] 实现状态流转
[ ] 实现可见性权限检查
```

### 4.4 VulnerabilityController

```
Red (测试):
[ ] test_submit_api - 测试提交接口
[ ] test_list_api - 测试列表接口
[ ] test_detail_api - 测试详情接口
[ ] test_update_api - 测试更新接口
[ ] test_delete_api - 测试删除接口

Green (实现):
[ ] 实现 VulnerabilityController
```

### 4.5 草稿功能

```
Red (测试):
[ ] test_save_draft - 测试保存草稿
[ ] test_update_draft - 测试更新草稿
[ ] test_max_5_drafts - 测试最多 5 个草稿
[ ] test_draft_count_exactly_5 - 测试草稿数刚好达到 5 个的边界情况
[ ] test_delete_draft_on_submit - 测试提交后删除草稿
[ ] test_get_drafts - 测试获取草稿列表
[ ] test_draft_auto_save_timer - 测试前端每 5 秒自动保存

错误码测试:
[ ] test_exceed_draft_limit_returns_VULN_004 - 测试超出草稿限制返回正确错误码

Green (实现):
[ ] 实现草稿保存逻辑
[ ] 实现草稿数量限制
[ ] 前端实现定时保存
```
Red (测试):
[ ] test_save_draft - 测试保存草稿
[ ] test_update_draft - 测试更新草稿
[ ] test_max_5_drafts - 测试最多5个草稿
[ ] test_draft_count_exactly_5 - 测试草稿数刚好达到5个的边界情况
[ ] test_delete_draft_on_submit - 测试提交后删除草稿
[ ] test_get_drafts - 测试获取草稿列表
[ ] test_draft_auto_save_timer - 测试前端每5秒自动保存

Green (实现):
[ ] 实现草稿保存逻辑
[ ] 实现草稿数量限制
[ ] 前端实现定时保存
```

---

## 阶段五：审核模块

### 5.1 审核相关实体

```
Red (测试):
[ ] test_status_history_creation - 测试状态历史
[ ] test_comment_creation - 测试评论

Green (实现):
[ ] 创建 VulnerabilityStatusHistory 实体
[ ] 创建 VulnerabilityComment 实体
```

### 5.2 ReviewService

```
Red (测试):
[ ] test_approve_vulnerability - 测试审核通过
[ ] test_reject_vulnerability - 测试审核拒绝
[ ] test_resubmit_vulnerability - 测试重新提交
[ ] test_get_pending_reviews - 测试待审核列表

审核员权限测试:
[ ] test_admin_can_review - 测试管理员可以审核
[ ] test_normal_user_cannot_review - 测试普通用户不能审核
[ ] test_admin_review_own_project - 测试管理员审核自己管理的项目

Green (实现):
[ ] 实现审核状态变更
[ ] 实现重新提交逻辑
[ ] 实现审核权限检查
```

### 5.3 ReviewController

```
Red (测试):
[ ] test_approve_api - 测试通过接口
[ ] test_reject_api - 测试拒绝接口
[ ] test_pending_list_api - 测试待审核列表接口

Green (实现):
[ ] 实现 ReviewController
```

---

## 阶段六：用户组模块 (可选管理功能)

### 6.1 UserGroup 实体

```
Red (测试):
[ ] test_user_group_creation - 测试用户组创建

Green (实现):
[ ] 创建 UserGroup 实体
[ ] 创建 UserGroupMember 实体
[ ] 创建 UserGroupProject 实体
```

### 6.2 UserGroupRepository

```
Red (测试):
[ ] test_find_by_name - 测试按名称查询
[ ] test_find_members_by_group - 测试查询组成员

Green (实现):
[ ] 实现 UserGroupRepository
[ ] 实现关联查询
```

### 6.3 UserGroupService

```
Red (测试):
[ ] test_create_user_group - 测试创建用户组
[ ] test_add_member_to_group - 测试添加成员
[ ] test_remove_member_from_group - 测试移除成员
[ ] test_assign_group_to_project - 测试分配项目

Green (实现):
[ ] 实现 UserGroupService
[ ] 实现成员管理
[ ] 实现项目关联
```

### 6.4 UserGroupController

```
Red (测试):
[ ] test_crud_api - 测试 CRUD 接口

Green (实现):
[ ] 实现 UserGroupController
```

---

## 阶段七：后端集成测试

```
业务流程测试:
[ ] test_user_project_flow - 用户创建项目流程
[ ] test_vulnerability_submit_flow - 漏洞提交流程
[ ] test_review_flow - 审核流程
[ ] test_draft_flow - 草稿流程
[ ] test_full_business_flow - 完整业务流程

分页参数测试:
[ ] test_pagination_default_page_size - 测试默认分页参数
[ ] test_pagination_custom_page_size - 测试自定义分页大小
[ ] test_pagination_sort_and_order - 测试排序和方向参数
[ ] test_pagination_max_page_size_limit - 测试分页大小上限

错误码测试:
[ ] test_error_code_format - 测试错误码格式规范
[ ] test_error_response_structure - 测试错误响应结构

异常场景测试:
[ ] test_concurrent_draft_save - 测试并发保存草稿
[ ] test_duplicate_project_slug - 测试项目 slug 重复
[ ] test_vulnerability_invalid_severity - 测试无效的严重等级
[ ] test_vulnerability_empty_required_field - 测试必填字段为空

安全测试 (Demo 阶段基础验证):
[ ] test_xss_in_vulnerability_description - 测试 XSS 攻击防护
[ ] test_sql_injection_in_search - 测试 SQL 注入防护

文件上传测试:
[ ] test_file_upload_valid_type - 测试上传有效类型文件
[ ] test_file_upload_invalid_type - 测试上传无效类型文件
[ ] test_file_upload_exceeds_size - 测试上传超大文件
[ ] test_file_upload_malicious_filename - 测试恶意文件名

搜索功能测试:
[ ] test_search_vulnerability_by_title - 测试按标题搜索漏洞
[ ] test_search_project_by_name - 测试按名称搜索项目
[ ] test_search_with_no_results - 测试搜索无结果
```
Red (测试):
[ ] test_crud_api - 测试 CRUD 接口

Green (实现):
[ ] 实现 UserGroupController
```

---

## 阶段七：后端集成测试

```
业务流程测试:
[ ] test_user_project_flow - 用户创建项目流程
[ ] test_vulnerability_submit_flow - 漏洞提交流程
[ ] test_review_flow - 审核流程
[ ] test_draft_flow - 草稿流程
[ ] test_full_business_flow - 完整业务流程

异常场景测试:
[ ] test_concurrent_draft_save - 测试并发保存草稿
[ ] test_duplicate_project_slug - 测试项目slug重复
[ ] test_vulnerability_invalid_severity - 测试无效的严重等级
[ ] test_vulnerability_empty_required_field - 测试必填字段为空

安全测试 (Demo阶段基础验证):
[ ] test_xss_in_vulnerability_description - 测试XSS攻击防护
[ ] test_sql_injection_in_search - 测试SQL注入防护

文件上传测试:
[ ] test_file_upload_valid_type - 测试上传有效类型文件
[ ] test_file_upload_invalid_type - 测试上传无效类型文件
[ ] test_file_upload_exceeds_size - 测试上传超大文件
[ ] test_file_upload_malicious_filename - 测试恶意文件名
```

---

## 阶段八：前端开发

### 8.1 项目初始化

```
任务:
[ ] 创建 Vue 3 + Vite 项目
[ ] 添加依赖:
    - Vue Router
    - Pinia (状态管理)
    - Element Plus
    - Axios
    - Vitest
    - Vue Test Utils
[ ] 配置路由
[ ] 配置 Element Plus
```

### 8.2 基础设施

```
Red (测试):
[ ] test_api_request - 测试 API 请求封装
[ ] test_store_state - 测试状态管理
[ ] test_pagination_params - 测试分页参数传递

Green (实现):
[ ] 配置 Axios 拦截器
[ ] 配置 Pinia 状态管理
[ ] 创建 API 服务层
[ ] 封装统一分页参数
```

### 8.3 项目列表/详情

```
Red (测试):
[ ] test_load_projects - 测试加载项目列表
[ ] test_view_project_detail - 测试查看项目详情
[ ] test_project_list_pagination - 测试项目列表分页
[ ] test_project_list_sort - 测试项目列表排序

Green (实现):
[ ] 实现项目列表页
[ ] 实现项目详情页
[ ] 实现分页组件
```

### 8.4 漏洞列表/详情/提交

```
Red (测试):
[ ] test_load_vulnerabilities - 测试加载漏洞列表
[ ] test_view_vulnerability_detail - 测试查看漏洞详情
[ ] test_submit_vulnerability - 测试提交漏洞
[ ] test_draft_auto_save - 测试草稿自动保存
[ ] test_cvss_input_optional - 测试 CVSS 输入为可选
[ ] test_vulnerability_list_filter_by_permission - 测试按权限过滤漏洞列表
[ ] test_vulnerability_list_pagination - 测试漏洞列表分页
[ ] test_vulnerability_list_sort - 测试漏洞列表排序

Green (实现):
[ ] 实现漏洞广场
[ ] 实现漏洞详情页
[ ] 实现漏洞提交页
[ ] 实现草稿功能
[ ] 实现 CVSS 输入组件
[ ] 实现搜索预留接口
```
Red (测试):
[ ] test_load_vulnerabilities - 测试加载漏洞列表
[ ] test_view_vulnerability_detail - 测试查看漏洞详情
[ ] test_submit_vulnerability - 测试提交漏洞
[ ] test_draft_auto_save - 测试草稿自动保存
[ ] test_cvss_input_optional - 测试CVSS输入为可选
[ ] test_vulnerability_list_filter_by_permission - 测试按权限过滤漏洞列表

Green (实现):
[ ] 实现漏洞广场
[ ] 实现漏洞详情页
[ ] 实现漏洞提交页
[ ] 实现草稿功能
[ ] 实现CVSS输入组件
```

### 8.5 我的漏洞

```
Red (测试):
[ ] test_my_vulnerabilities_list - 测试我的漏洞列表
[ ] test_view_vulnerability_status - 测试查看漏洞状态

Green (实现):
[ ] 实现我的漏洞页面
```

### 8.6 后台管理

```
Red (测试):
[ ] test_user_management - 测试用户管理
[ ] test_project_management - 测试项目管理
[ ] test_vulnerability_review - 测试漏洞审核
[ ] test_featured_vulnerability - 测试精品漏洞标记

权限相关测试:
[ ] test_menu_visibility_by_role - 测试菜单按角色显示
[ ] test_admin_access_review_page - 测试管理员可访问审核页
[ ] test_normal_user_no_admin_access - 测试普通用户无后台权限

Green (实现):
[ ] 实现用户管理页面
[ ] 实现项目管理页面
[ ] 实现漏洞审核页面
[ ] 实现精品漏洞管理
[ ] 实现权限菜单控制
```

---

## 阶段九：前端集成测试

```
[ ] test_project_flow - 项目操作流程
[ ] test_vulnerability_flow - 漏洞操作流程
[ ] test_review_flow - 审核操作流程
```

---

## 阶段十：端到端测试

```
[ ] e2e_user_create_project - 用户创建项目
[ ] e2e_submit_vulnerability - 提交漏洞
[ ] e2e_review_vulnerability - 审核漏洞
[ ] e2e_full_flow - 完整业务流程
```

---

## 阶段十一：认证鉴权阶段 (Demo完成后)

### 11.1 后端认证

```
Red (测试):
[ ] test_login_success - 测试登录成功
[ ] test_login_wrong_password - 测试密码错误
[ ] test_register_success - 测试注册成功
[ ] test_jwt_validation - 测试 JWT 验证
[ ] test_role_permission - 测试角色权限

Green (实现):
[ ] 添加 Spring Security + JWT 依赖
[ ] 实现登录/注册 API
[ ] 实现 JWT Filter
[ ] 实现角色权限控制
```

### 11.2 前端认证

```
Red (测试):
[ ] test_login_form - 测试登录表单
[ ] test_login_redirect - 测试登录跳转
[ ] test_route_guard - 测试路由守卫

Green (实现):
[ ] 实现登录页面
[ ] 实现注册页面
[ ] 实现路由守卫
[ ] 实现 Token 存储
```

---

## 测试文件结构

```
后端:
src/test/java/com/vulnplanet/
├── entity/
│   ├── UserEntityTest.java
│   ├── RoleEntityTest.java
│   └── ...
├── repository/
│   ├── UserRepositoryTest.java
│   └── ...
├── service/
│   ├── UserServiceTest.java
│   ├── AuthServiceTest.java
│   └── ...
├── controller/
│   ├── AuthControllerTest.java
│   └── ...
└── integration/
    └── VulnerabilityFlowTest.java

前端:
src/
├── __tests__/
│   ├── components/
│   ├── views/
│   └── services/
```

---

## 验收标准

| 模块 | 标准 |
|------|------|
| 用户模块 | 注册、登录、权限控制正常工作 |
| 用户组 | CRUD + 成员管理 + 项目关联正常 |
| 项目 | CRUD + 资产范围 + 可见性正常 |
| 漏洞 | 提交、审核、草稿、可见性正常 |
| 前端 | 页面正常交互，API 正常调用 |

---

## 更新日志

| 日期 | 版本 | 更新内容 |
|------|------|----------|
| 2026-03-01 | 1.0 | 初始版本 |
