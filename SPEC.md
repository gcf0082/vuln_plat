# 漏洞星球 (VulnPlanet) 设计需求文档

## 1. 项目概述

### 1.1 项目背景

漏洞星球 (VulnPlanet) 是一个面向企业的漏洞众测平台，旨在帮助企业建立安全众测机制，连接安全研究人员与企业安全团队，发现并修复安全漏洞。平台参考 HackerOne 模式，提供漏洞提交、审核、管理、披露等全流程支持。

### 1.2 项目目标

- 为企业提供安全漏洞收集渠道
- 激励安全研究人员参与漏洞发现
- 提供完整的漏洞管理生命周期
- 建立安全研究人员与企业之间的沟通桥梁
- **国际化**: 第一版仅支持中文，预留英文扩展能力

### 1.3 项目类型

- **项目性质**: 开源项目
- **部署方式**: 可自行部署使用
- **是否需要赏金**: 否（纯漏洞收集与披露平台）

---

## 2. 技术架构

### 2.1 技术栈

| 层级 | 技术选型 |
|------|----------|
| 前端 | Vue 3 + TypeScript + Element Plus + Vite |
| 后端 | Spring Boot 3.x + Java 17 |
| 数据库 | H2 |
| 认证 | JWT (JSON Web Token) |
| 文件存储 | 本地文件系统 |

### 2.2 系统架构图

```
┌─────────────────────────────────────────────────────────────┐
│                        前端 (SPA 单页面应用)                   │
│                   Vue 3 + Element Plus                       │
├─────────────────────────────────────────────────────────────┤
│                        API 网关 / Nginx                       │
├─────────────────────────────────────────────────────────────┤
│                      后端服务 (RESTful API)                    │
│                   Spring Boot 3.x                            │
├─────────────────────────────────────────────────────────────┤
│                        数据库                                 │
│                       H2                                      │
└─────────────────────────────────────────────────────────────┘
```

### 2.3 系统模块划分

```
┌─────────────────────────────────────────────────────────────┐
│                      VulnPlanet 平台                          │
├──────────────┬──────────────┬──────────────┬────────────────┤
│   用户模块    │   用户组模块  │   项目模块    │   漏洞模块     │
│              │              │              │                │
│ - 注册/登录   │ - 用户组创建  │ - 项目创建    │ - 漏洞提交     │
│ - 用户资料    │ - 用户分配    │ - 项目管理    │ - 漏洞列表     │
│ - 角色管理    │ - 角色设置    │ - 资产范围    │ - 漏洞详情     │
│ - 权限控制    │ - 项目关联    │ - 漏洞可见性  │ - 漏洞审核     │
├──────────────┴──────────────┴──────────────┴────────────────┤
│                       公共模块                                │
│                                                                 │
│ - 首页/仪表盘  - 漏洞广场  - 项目列表  - 个人中心              │
└─────────────────────────────────────────────────────────────┘
```

---

## 3. 角色与权限

### 3.1 角色定义

| 角色 | 描述 | 权限范围 |
|------|------|----------|
| **超级管理员** | 系统最高权限 | 系统全局管理、用户管理、用户组管理、所有项目操作、系统设置 |
| **管理员** | 项目与漏洞管理者 | 创建/管理项目、审核漏洞、管理项目成员、查看项目统计 |
| **普通用户** | 安全研究员 | 提交漏洞、查看自己提交的漏洞、参与漏洞讨论 |

> **注**: 审核员由管理员兼任，不单独设立角色。管理员可对自己管理的项目进行漏洞审核。

### 3.2 菜单权限 (按角色动态显示)

| 菜单项 | 超级管理员 | 管理员 | 普通用户 |
|--------|:----------:|:------:|:--------:|
| 首页 | ✓ | ✓ | ✓ |
| 漏洞广场 | ✓ | ✓ | ✓ |
| 项目列表 | ✓ | ✓ | ✓ |
| 我的漏洞 | ✓ | ✓ | ✓ |
| 个人中心 | ✓ | ✓ | ✓ |
| 用户管理 | ✓ | - | - |
| 用户组管理 | ✓ | - | - |
| 项目管理 | ✓ | ✓ | - |
| 漏洞审核 | ✓ | ✓ | - |
| 精品漏洞 | ✓ | ✓ | - |
| 系统设置 | ✓ | - | - |

---

## 4. 功能模块详细设计

### 4.1 用户模块

#### 4.1.1 用户注册与登录

- **注册方式**: 邮箱注册
- **登录方式**: 邮箱 + 密码登录
- **Token机制**: JWT短期访问Token + 长期刷新Token
- **密码存储**: BCrypt哈希加密

#### 4.1.2 用户资料

```yaml
基本信息:
  - 用户名 (唯一)
  - 邮箱 (唯一)
  - 头像
  - 个人简介
  - 技术专长标签
  - 注册时间
  - 最后登录时间

统计信息:
  - 已提交漏洞数
  - 已确认漏洞数
  - 精品漏洞数
```

#### 4.1.3 用户管理功能 (超级管理员)

- 查看用户列表 (分页、搜索、筛选)
- 创建新用户
- 编辑用户信息
- 禁用/启用用户
- 删除用户
- 分配用户角色
- 查看用户活动日志

### 4.2 用户组模块

#### 4.2.1 用户组概述

用户组用于批量管理用户权限，一组内的用户拥有相同的角色，并可关联多个项目。

#### 4.2.2 用户组功能

```yaml
用户组信息:
  - 组名 (唯一)
  - 组描述
  - 角色 (继承给组内用户)
  - 创建人
  - 创建时间

组成员管理:
  - 添加用户到组
  - 移除用户
  - 查看组成员列表

项目关联:
  - 关联项目 (多对多)
  - 取消关联
  - 查看已关联项目列表
```

#### 4.2.3 权限继承机制

```yaml
角色优先级定义:
  - 超级管理员: 1 (最高)
  - 管理员: 2
  - 普通用户: 3 (最低)

权限计算公式:
  用户有效权限 = min(用户个人角色优先级, 用户所在用户组的角色优先级)

示例:
  - 用户个人角色=普通用户(3), 用户组角色=管理员(2)
  - 有效角色 = min(3, 2) = 2 → 获得管理员权限

项目关联权限:
  用户组关联项目 → 组内用户自动获得项目成员资格
```

### 4.3 项目模块

#### 4.3.1 项目概述

项目是企业/组织创建的漏洞收集容器，每个项目代表一个独立的漏洞赏金计划或安全测试范围。

#### 4.3.2 项目创建

```yaml
项目基本信息:
  - 项目名称 (必填)
  - 项目描述 (必填)
  - 项目Logo (可选)
  - 项目类型:
    - 公开项目 (所有安全研究员可见)
    - 私有项目 (仅受邀研究员可见)
  - 状态: 草稿/活跃/暂停/已结束

漏洞可见性:
  - 全局可见: 所有登录用户可查看项目漏洞
  - 项目内可见: 仅项目成员可查看项目漏洞

资产范围 (Scope):
  - 域名范围 (支持通配符，如 *.example.com)
  - IP地址范围
  - 移动应用包名
  - API端点
  - 代码仓库 (可选)

规则设置:
  - 漏洞披露政策
  - 禁止测试的行为
  - 响应时间要求

团队成员:
  - 项目管理员
  - 审核员
  - 观察员
```

#### 4.3.3 项目管理功能

| 功能 | 描述 |
|------|------|
| 创建项目 | 创建新的漏洞收集项目 |
| 编辑项目 | 修改项目信息、资产范围、规则 |
| 删除项目 | 软删除项目 (保留漏洞数据) |
| 项目列表 | 查看所有项目 (按状态、类型筛选) |
| 项目详情 | 查看项目统计、漏洞列表 |
| 项目设置 | 配置项目规则、团队成员 |
| 邀请成员 | 邀请用户加入项目 |

#### 4.3.4 项目统计

- 总漏洞数
- 各严重等级漏洞数量
- 已确认漏洞数
- 活跃研究员数

### 4.4 漏洞模块

#### 4.4.1 漏洞提交

安全研究员提交漏洞报告，包含以下内容：

```yaml
基本信息:
  - 漏洞标题 (必填)
  - 漏洞类型 (必选)
  - 严重等级 (必选): 严重/高危/中危/低危/信息
  - 影响描述 (必填)

技术细节:
  - 漏洞描述 (必填，Markdown支持)
  - 复现步骤 (必填)
  - PoC代码/截图 (可选上传)
  - 修复建议 (可选)
  - CVSS评分 (可选，提交者自评，0.0-10.0)
  - CVSS Vector (可选，提交者填写，如 AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H)

关联信息:
  - 所属项目 (必选)
  - 影响的URL/功能点
  - 标签 (可选)
```

##### 草稿功能

- **自动保存**: 编辑漏洞时，每隔5秒自动保存内容到草稿
- **草稿数量限制**: 每个用户最多保存5个草稿，超出后自动删除最早的草稿
- **草稿列表**: 用户可在"我的漏洞"页面查看草稿列表
- **恢复草稿**: 用户可从草稿恢复内容继续编辑
- **提交删除**: 漏洞正式提交后，关联的草稿自动删除

#### 4.4.2 漏洞类型分类

| 分类 | 说明 |
|------|------|
| Web安全 | SQL注入、XSS、CSRF、SSRF、命令注入等 |
| 移动安全 | Android/iOS应用漏洞 |
| API安全 | API接口漏洞、越权访问 |
| 身份认证 | 认证绕过、会话管理问题 |
| 权限控制 | 越权操作、访问控制 |
| 加密问题 | 弱加密、加密实现问题 |
| 配置错误 | 安全配置不当、信息泄露 |
| 其他 | 其他类型漏洞 |

#### 4.4.3 严重等级定义

| 等级 | CVSS评分 | 描述 |
|------|----------|------|
| 严重 | 9.0-10.0 | 可导致完全系统接管、数据大规模泄露 |
| 高危 | 7.0-8.9 | 可导致敏感数据泄露、关键功能被利用 |
| 中危 | 4.0-6.9 | 影响有限，需特定条件才能利用 |
| 低危 | 0.1-3.9 | 影响极小，难以利用 |
| 信息 | 0.0 | 仅信息收集，无实际漏洞 |

#### 4.4.4 漏洞生命周期

```
新建 → 待审核 → 审核中 → 已确认 (可见) / 已拒绝 → 重新提交 → 待审核
```

**说明**: 漏洞审核通过后（已确认状态）即可见。审核拒绝后，提交人可修改内容重新提交。

| 状态 | 描述 | 可执行操作 |
|------|------|------------|
| **新建** | 漏洞刚提交 | 提交者修改、删除 |
| **待审核** | 等待分配审核员 | 管理员分配审核员 |
| **审核中** | 正在审核 | 审核员审核 |
| **已确认** | 漏洞有效，确认接收，**审核通过后漏洞可见** | 漏洞显示在漏洞列表 |
| **已拒绝** | 漏洞无效/不在范围内，填写拒绝原因 | 提交者修改后重新提交 |
| **重新提交** | 基于被拒绝的漏洞修改后再次提交 | 进入待审核状态 |

#### 4.4.5 漏洞可见性逻辑

```
项目漏洞可见性配置:
├── 全局可见: 所有登录用户可查看
└── 项目内可见: 仅项目成员可查看

漏洞可见条件:
- 漏洞状态为"已确认"（审核通过）时才可见
- 漏洞提交者始终可见自己的漏洞
- 管理员可查看所管理项目的所有漏洞

查看权限判断规则:
1. 漏洞所在项目设为"全局可见" + 漏洞状态为已确认 → 所有登录用户可见
2. 漏洞所在项目设为"项目内可见" + 漏洞状态为已确认 → 用户必须是项目成员 或 超级管理员
3. 漏洞提交者始终可见自己的漏洞（任何状态）
4. 管理员可查看所管理项目的所有漏洞（任何状态）
```

#### 4.4.6 漏洞列表与筛选

- 按项目筛选
- 按状态筛选
- 按严重等级筛选
- 按提交时间筛选
- 按漏洞类型筛选
- 按提交者筛选
- 关键词搜索

#### 4.4.7 漏洞详情页

- 漏洞完整信息
- 漏洞状态变更历史
- 审核流程记录
- 漏洞评论/讨论
- 附件下载
- 漏洞评分 (CVSS v3.1 可选)

### 4.5 审核模块

#### 4.5.1 审核流程

1. **漏洞分配**: 管理员/系统分配漏洞给审核员
2. **初审**: 审核员验证漏洞有效性
3. **定级**: 审核员确定/调整漏洞严重等级
4. **审核意见**: 填写审核意见
5. **状态更新**: 变更漏洞状态

#### 4.5.2 审核操作

| 操作 | 描述 |
|------|------|
| 通过 | 漏洞有效，标记为已确认，漏洞可见 |
| 拒绝 | 漏洞无效，填写拒绝原因，漏洞不可见 |
| 标记精品 | 将漏洞标记为精品漏洞 |

#### 4.5.3 审核管理功能

- 待审核漏洞列表
- 审核操作: 通过/拒绝
- 批量审核
- 审核历史记录
- 审核时效统计

### 4.6 首页与展示模块

#### 4.6.1 首页

- 平台概览统计 (漏洞总数、项目数、用户数)
- 最新漏洞列表 (受权限控制)
- 精品漏洞展示
- 活跃项目列表

#### 4.6.2 漏洞广场

- 分页展示所有可见漏洞
- 筛选功能: 项目、严重等级、类型、时间
- 搜索功能
- 漏洞预览卡片

#### 4.6.3 项目列表

- 公开项目列表
- 项目搜索
- 项目详情入口

#### 4.6.4 精品漏洞

精品漏洞标记条件:

- 高严重等级漏洞
- 漏洞报告质量评分高
- 审核员手动标记

精品漏洞展示:

- 精选漏洞列表页
- 首页精品漏洞推荐

### 4.7 个人中心

| 功能 | 描述 |
|------|------|
| 基本信息 | 查看/编辑头像、用户名、邮箱、个人简介 |
| 修改密码 | 修改登录密码 |
| 我的漏洞 | 查看自己提交的漏洞列表、状态、统计 |
| 我的消息 | 系统通知、漏洞状态变更通知 |

---

## 5. 数据库设计

### 5.1 数据表总览

| 表名 | 说明 |
|------|------|
| users | 用户表 |
| roles | 角色表 |
| user_groups | 用户组表 |
| user_group_members | 用户组成员关联表 |
| user_group_projects | 用户组与项目关联表 |
| projects | 项目表 |
| project_scopes | 项目资产范围表 |
| project_members | 项目成员表 |
| vulnerabilities | 漏洞表 |
| vulnerability_drafts | 漏洞草稿表 |
| vulnerability_attachments | 漏洞附件表 |
| vulnerability_status_history | 漏洞状态历史表 |
| vulnerability_comments | 漏洞评论表 |

### 5.2 详细表结构

#### 5.2.1 用户表 (users)

```sql
CREATE TABLE users (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    avatar_url VARCHAR(500),
    bio TEXT,
    role_id BIGINT NOT NULL DEFAULT 3,
    is_active BOOLEAN DEFAULT TRUE,
    email_verified BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP,
    FOREIGN KEY (role_id) REFERENCES roles(id)
);
```

#### 5.2.2 角色表 (roles)

```sql
CREATE TABLE roles (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL,
    description VARCHAR(255),
    permissions TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

#### 5.2.3 用户组表 (user_groups)

```sql
CREATE TABLE user_groups (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    description TEXT,
    role_id BIGINT NOT NULL,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (role_id) REFERENCES roles(id),
    FOREIGN KEY (created_by) REFERENCES users(id)
);
```

#### 5.2.4 用户组成员关联表 (user_group_members)

```sql
CREATE TABLE user_group_members (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    group_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (group_id) REFERENCES user_groups(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE(group_id, user_id)
);
```

#### 5.2.5 用户组与项目关联表 (user_group_projects)

```sql
CREATE TABLE user_group_projects (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    group_id BIGINT NOT NULL,
    project_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (group_id) REFERENCES user_groups(id) ON DELETE CASCADE,
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    UNIQUE(group_id, project_id)
);
```

#### 5.2.6 项目表 (projects)

```sql
CREATE TABLE projects (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    slug VARCHAR(100) UNIQUE NOT NULL,
    description TEXT,
    logo_url VARCHAR(500),
    project_type VARCHAR(20) DEFAULT 'public',
    visibility VARCHAR(20) DEFAULT 'global',
    status VARCHAR(20) DEFAULT 'draft',
    disclosure_policy TEXT,
    rules TEXT,
    created_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(id)
);
```

#### 5.2.7 项目资产范围表 (project_scopes)

```sql
CREATE TABLE project_scopes (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    project_id BIGINT NOT NULL,
    scope_type VARCHAR(50) NOT NULL,
    scope_value TEXT NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE
);
```

#### 5.2.8 项目成员表 (project_members)

```sql
CREATE TABLE project_members (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    project_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    role VARCHAR(50) DEFAULT 'member',
    invited_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (invited_by) REFERENCES users(id),
    UNIQUE(project_id, user_id)
);
```

#### 5.2.9 漏洞表 (vulnerabilities)

```sql
CREATE TABLE vulnerabilities (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    title VARCHAR(500) NOT NULL,
    description TEXT NOT NULL,
    severity VARCHAR(20) NOT NULL,
    vulnerability_type VARCHAR(50) NOT NULL,
    status VARCHAR(20) DEFAULT 'new',
    project_id BIGINT NOT NULL,
    reporter_id BIGINT NOT NULL,
    cvss_score DECIMAL(3,1),
    cvss_vector VARCHAR(100),
    impact TEXT,
    steps_to_reproduce TEXT,
    remediation TEXT,
    is_published BOOLEAN DEFAULT FALSE,
    is_featured BOOLEAN DEFAULT FALSE,
    rejected_reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP,
    FOREIGN KEY (project_id) REFERENCES projects(id),
    FOREIGN KEY (reporter_id) REFERENCES users(id)
);

-- 索引
CREATE INDEX idx_vulnerabilities_project_id ON vulnerabilities(project_id);
CREATE INDEX idx_vulnerabilities_reporter_id ON vulnerabilities(reporter_id);
CREATE INDEX idx_vulnerabilities_status ON vulnerabilities(status);
CREATE INDEX idx_vulnerabilities_severity ON vulnerabilities(severity);
CREATE INDEX idx_vulnerabilities_deleted_at ON vulnerabilities(deleted_at);
```

> **注**: `deleted_at` 字段用于软删除，删除漏洞时设置此字段而非物理删除，保留漏洞历史记录。

#### 5.2.10 漏洞草稿表 (vulnerability_drafts)

```sql
CREATE TABLE vulnerability_drafts (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL,
    project_id BIGINT,
    title VARCHAR(500),
    description TEXT,
    severity VARCHAR(20),
    vulnerability_type VARCHAR(50),
    impact TEXT,
    steps_to_reproduce TEXT,
    remediation TEXT,
    tags VARCHAR(500),
    affected_url VARCHAR(500),
    cvss_score DECIMAL(3,1),
    cvss_vector VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (project_id) REFERENCES projects(id) ON DELETE SET NULL
);
```

#### 5.2.11 漏洞附件表 (vulnerability_attachments)

```sql
CREATE TABLE vulnerability_attachments (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    vulnerability_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_type VARCHAR(50),
    file_size BIGINT,
    uploaded_by BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (vulnerability_id) REFERENCES vulnerabilities(id) ON DELETE CASCADE,
    FOREIGN KEY (uploaded_by) REFERENCES users(id)
);
```

#### 5.2.12 漏洞状态历史表 (vulnerability_status_history)

```sql
CREATE TABLE vulnerability_status_history (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    vulnerability_id BIGINT NOT NULL,
    old_status VARCHAR(20),
    new_status VARCHAR(20) NOT NULL,
    changed_by BIGINT NOT NULL,
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (vulnerability_id) REFERENCES vulnerabilities(id) ON DELETE CASCADE,
    FOREIGN KEY (changed_by) REFERENCES users(id)
);
```

#### 5.2.13 漏洞评论表 (vulnerability_comments)

```sql
CREATE TABLE vulnerability_comments (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    vulnerability_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (vulnerability_id) REFERENCES vulnerabilities(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

---

## 6. API 设计

### 6.1 API 结构

```
API Base URL: /api/v1
认证方式: Bearer Token (JWT)
请求格式: JSON
响应格式: JSON
```

### 6.2 认证接口

| 方法 | 路径 | 描述 |
|------|------|------|
| POST | /auth/register | 用户注册 |
| POST | /auth/login | 用户登录 |
| POST | /auth/logout | 用户登出 |
| POST | /auth/refresh | 刷新Token |
| GET | /auth/me | 获取当前用户信息 |

### 6.3 用户接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /users | 用户列表 (超级管理员) |
| POST | /users | 创建用户 (超级管理员) |
| GET | /users/:id | 用户详情 |
| PUT | /users/:id | 更新用户 |
| DELETE | /users/:id | 删除用户 (超级管理员) |
| PUT | /users/:id/role | 修改用户角色 (超级管理员) |

### 6.4 用户组接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /user-groups | 用户组列表 |
| POST | /user-groups | 创建用户组 |
| GET | /user-groups/:id | 用户组详情 |
| PUT | /user-groups/:id | 更新用户组 |
| DELETE | /user-groups/:id | 删除用户组 |
| GET | /user-groups/:id/members | 组成员列表 |
| POST | /user-groups/:id/members | 添加成员 |
| DELETE | /user-groups/:id/members/:userId | 移除成员 |
| GET | /user-groups/:id/projects | 关联项目列表 |
| POST | /user-groups/:id/projects | 关联项目 |

### 6.5 项目接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /projects | 项目列表 |
| POST | /projects | 创建项目 |
| GET | /projects/:id | 项目详情 |
| PUT | /projects/:id | 更新项目 |
| DELETE | /projects/:id | 删除项目 |
| GET | /projects/:id/scopes | 资产范围列表 |
| POST | /projects/:id/scopes | 添加资产范围 |
| DELETE | /projects/:id/scopes/:scopeId | 删除资产范围 |
| GET | /projects/:id/members | 项目成员列表 |
| POST | /projects/:id/members | 添加项目成员 |
| DELETE | /projects/:id/members/:userId | 移除项目成员 |

### 6.6 漏洞接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /vulnerabilities | 漏洞列表 |
| POST | /vulnerabilities | 提交漏洞 |
| GET | /vulnerabilities/:id | 漏洞详情 |
| PUT | /vulnerabilities/:id | 更新漏洞 |
| DELETE | /vulnerabilities/:id | 删除漏洞 |
| GET | /vulnerabilities/:id/history | 漏洞历史 |
| GET | /vulnerabilities/:id/comments | 漏洞评论 |
| POST | /vulnerabilities/:id/comments | 添加评论 |
| PUT | /vulnerabilities/:id/featured | 标记/取消精品 |

### 6.6.1 草稿接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /vulnerabilities/drafts | 草稿列表 |
| POST | /vulnerabilities/drafts | 创建/更新草稿 (自动保存) |
| GET | /vulnerabilities/drafts/:id | 草稿详情 |
| DELETE | /vulnerabilities/drafts/:id | 删除草稿 |

### 6.7 审核接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /reviews | 待审核漏洞列表 |
| POST | /reviews/:id/assign | 分配审核员 |
| POST | /reviews/:id/approve | 通过漏洞 |
| POST | /reviews/:id/reject | 拒绝漏洞 |

### 6.8 首页接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | /home | 首页数据 |
| GET | /vulnerabilities/latest | 最新漏洞 |
| GET | /vulnerabilities/featured | 精品漏洞 |

### 6.9 响应格式

```json
// 成功响应
{
  "success": true,
  "data": { ... },
  "message": "操作成功"
}

// 错误响应
{
  "success": false,
  "error": {
    "code": "ERROR_CODE",
    "message": "错误描述"
  }
}

// 分页响应
{
  "success": true,
  "data": [...],
  "pagination": {
    "page": 1,
    "page_size": 20,
    "total": 100,
    "total_pages": 5
  }
}
```

### 6.10 错误码规范

错误码采用 **4 位数字** 格式，按模块分段管理。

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

> **注**: 完整错误码清单请参考 `API.md` 文档。
```

### 6.11 分页参数规范

所有列表接口统一使用以下分页参数：

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| page | integer | 否 | 1 | 页码，从 1 开始 |
| page_size | integer | 否 | 20 | 每页数量，最大 100 |
| sort | string | 否 | created_at | 排序字段 |
| order | string | 否 | desc | 排序方向：asc/desc |

**示例**:
```
GET /api/v1/vulnerabilities?page=1&page_size=20&sort=created_at&order=desc
GET /api/v1/projects?page=1&page_size=10&sort=name&order=asc
```

---

## 7. 前端设计

### 7.1 页面路由

```
/                       首页
/vulnerabilities        漏洞广场
/projects               项目列表
/project/:id            项目详情
/vulnerability/:id     漏洞详情
/my-vulnerabilities     我的漏洞
/users                  用户管理 (admin)
/user-groups            用户组管理 (admin)
/admin/projects         项目管理 (admin)
/admin/reviews          漏洞审核 (admin)
/admin/featured         精品漏洞管理 (admin)
/admin/settings         系统设置 (super_admin)
/profile                个人中心
/login                  登录
/register               注册
```

### 7.2 菜单结构

```javascript
// 动态菜单配置
const menuConfig = [
  {
    path: '/',
    name: '首页',
    icon: 'HomeFilled',
    roles: ['super_admin', 'admin', 'user']
  },
  {
    path: '/vulnerabilities',
    name: '漏洞广场',
    icon: 'Warning',
    roles: ['super_admin', 'admin', 'user']
  },
  {
    path: '/projects',
    name: '项目列表',
    icon: 'Folder',
    roles: ['super_admin', 'admin', 'user']
  },
  {
    path: '/my-vulnerabilities',
    name: '我的漏洞',
    icon: 'Document',
    roles: ['super_admin', 'admin', 'user']
  },
  {
    path: '/admin/users',
    name: '用户管理',
    icon: 'User',
    roles: ['super_admin']
  },
  {
    path: '/admin/user-groups',
    name: '用户组管理',
    icon: 'UserFilled',
    roles: ['super_admin']
  },
  {
    path: '/admin/projects',
    name: '项目管理',
    icon: 'FolderOpened',
    roles: ['super_admin', 'admin']
  },
  {
    path: '/admin/reviews',
    name: '漏洞审核',
    icon: 'Check',
    roles: ['super_admin', 'admin']
  },
  {
    path: '/admin/featured',
    name: '精品漏洞',
    icon: 'Star',
    roles: ['super_admin', 'admin']
  },
  {
    path: '/admin/settings',
    name: '系统设置',
    icon: 'Setting',
    roles: ['super_admin']
  },
  {
    path: '/profile',
    name: '个人中心',
    icon: 'User',
    roles: ['super_admin', 'admin', 'user']
  }
];
```

### 7.3 页面布局

```
┌─────────────────────────────────────────────────────────────┐
│  Logo    漏洞星球    [搜索框]    [消息]  [头像]  [用户名]    │
├────────────┬────────────────────────────────────────────────┤
│            │                                                 │
│  侧边栏菜单   │              主内容区域                        │
│            │                                                 │
│  - 首页     │                                                 │
│  - 漏洞广场  │                                                 │
│  - 项目列表  │                                                 │
│  - 我的漏洞  │                                                 │
│  - 用户管理  │                                                 │
│  - 项目管理  │                                                 │
│  - 漏洞审核  │                                                 │
│  - 系统设置  │                                                 │
│            │                                                 │
├────────────┴────────────────────────────────────────────────┤
│                      页脚                                     │
└─────────────────────────────────────────────────────────────┘
```

---

## 8. 安全考虑

### 8.1 身份认证与授权

- 密码使用 BCrypt 哈希存储
- JWT Token 短期访问 (24h) + 长期刷新 (7d)
- 敏感操作需要重新验证身份
- 权限检查在每个API端点实现

### 8.2 输入验证与过滤

- 所有用户输入进行验证 (Spring Validation)
- 防止 SQL 注入 (使用 JPA 参数化查询)
- 防止 XSS 攻击 (输出转义)
- 文件上传安全检查 (类型、大小限制)

#### 文件上传规格

```yaml
允许的文件类型:
  - image/png
  - image/jpeg
  - image/gif
  - application/pdf
  - text/plain
  - application/zip

限制规则:
  - 单文件大小限制: ≤10MB
  - 单个漏洞附件总数: ≤20个
  - 文件命名: UUID重命名，防止路径遍历攻击
  
存储位置:
  - /uploads/vulnerabilities/{year}/{month}/{uuid}.{ext}
```

### 8.3 漏洞报告安全

- 漏洞详情按权限可见性控制
- 附件存储隔离
- 敏感信息脱敏
- 漏洞披露时间控制

### 8.4 日志与审计

- 记录所有敏感操作
- 用户行为审计日志
- 漏洞状态变更记录

### 8.5 搜索架构 (预留)

```yaml
第一版实现:
  - 使用 JPA LIKE 查询
  - 支持漏洞标题、描述关键词搜索
  - 支持项目名称搜索

后续扩展 (无需重构):
  - 引入 Elasticsearch/Meilisearch
  - 支持全文检索、分词、高亮
  - 支持复杂搜索条件组合

代码预留建议:
  - 搜索逻辑封装在 Repository 层
  - 使用策略模式便于切换搜索引擎
  - 搜索参数使用统一 DTO
```

---

## 9. 国际化 (i18n) - 预留特性

### 9.1 支持语言

**第一版 (当前)**:
- 中文 (zh-CN) - 唯一支持语言

**后续版本预留**:
- 英文 (en-US)

### 9.2 国际化内容 (预留)

```yaml
第一版实现:
  - 所有界面文本使用中文
  - 错误消息使用中文
  - 通知消息使用中文

后续版本扩展:
  - 界面文本
  - 漏洞类型名称 (中英文对照)
  - 错误消息
  - 通知消息
```

### 9.3 代码预留建议

```javascript
// 前端：使用 i18n 框架但只配置中文
// 后续添加英文时可扩展
const i18n = createI18n({
  locale: 'zh-CN',
  fallbackLocale: 'zh-CN',
  messages: {
    'zh-CN': zhCNMessages
    // 'en-US': enUSMessages  // 后续添加
  }
})

// 后端：消息码预留
// 使用 message code 而非硬编码中文
// 例如：messageSource.getMessage("error.user.notFound", null, Locale.CHINA)
```

---

## 10. 开发计划建议

### 10.1 第一阶段: 核心功能 (MVP)

1. 用户注册登录
2. 项目管理 (CRUD)
3. 漏洞提交
4. 漏洞列表与详情
5. 漏洞审核
6. 首页与漏洞广场

### 10.2 第二阶段: 增强功能

1. 用户组管理
2. 漏洞可见性控制
3. 精品漏洞功能
4. 用户权限管理
5. 个人中心完善

### 10.3 第三阶段: 优化与扩展

1. **国际化扩展** (添加英文支持)
2. 性能优化
3. 移动端适配
4. 增强统计功能

---

## 11. 附录

### 11.1 漏洞类型列表

| 类型 | 英文 | 分类 |
|------|------|------|
| SQL注入 | SQL Injection | Web安全 |
| XSS跨站脚本 | Cross-Site Scripting | Web安全 |
| CSRF跨站请求伪造 | CSRF | Web安全 |
| SSRF服务端请求伪造 | SSRF | Web安全 |
| 命令注入 | Command Injection | Web安全 |
| 路径遍历 | Path Traversal | Web安全 |
| 文件上传 | File Upload | Web安全 |
| 身份认证绕过 | Authentication Bypass | 身份认证 |
| 敏感信息泄露 | Information Disclosure | 配置错误 |
| 暴力破解 | Brute Force | 身份认证 |
| 越权访问 | Broken Access Control | 权限控制 |
| 加密问题 | Cryptographic Issues | 加密 |
| 第三方依赖漏洞 | Dependency Vulnerability | 其他 |
| 其他 | Other | 其他 |

### 11.2 漏洞状态流转图

```
┌────────┐     ┌──────────┐    ┌─────────┐    ┌──────────┐
│  新建  │ ──► │  待审核  │ ──►│ 审核中  │ ──►│ 已确认   │ (可见)
└────────┘     └──────────┘    └─────────┘    └──────────┘
                    │               │
                    │               ▼
                    │         ┌──────────┐
                    └────────►│  已拒绝  │
                              └──────────┘
                                   │
                                   │ (修改后重新提交)
                                   ▼
                              ┌──────────┐
                              │  待审核  │ ──► 继续审核流程
                              └──────────┘
```

**说明**: 
- 漏洞状态为"已确认"时可见
- 审核拒绝后，提交人可修改内容重新提交，重新进入待审核状态
- 管理员（兼任审核员）可审核自己管理项目的漏洞




---

*文档版本: 1.0*
*创建时间: 2026-03-01*
*项目名称: 漏洞星球 (VulnPlanet)*
