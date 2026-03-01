# AGENTS.md - 漏洞星球 (VulnPlanet) 项目指南

本文档为 AI 编码代理提供项目开发指南。

## 项目概述

漏洞星球是一个企业漏洞众测平台，采用前后端分离架构。

### 技术栈

| 层级 | 技术 |
|------|------|
| 前端 | Vue 3 + TypeScript + Element Plus + Vite |
| 后端 | Spring Boot 3.x + Java 17 |
| 数据库 | H2 |
| 认证 | JWT (JSON Web Token) |
| 测试(后端) | JUnit 5 + Mockito |
| 测试(前端) | Vitest + Vue Test Utils |

## 构建与测试命令

### 后端 (Spring Boot)

```bash
# 构建项目
./mvnw clean package

# 运行应用
./mvnw spring-boot:run

# 运行所有测试
./mvnw test

# 运行单个测试类
./mvnw test -Dtest=UserServiceTest

# 运行单个测试方法
./mvnw test -Dtest=UserServiceTest#test_register_success

# 跳过测试构建
./mvnw package -DskipTests

# 代码检查 (如果有配置)
./mvnw checkstyle:check
```

### 前端 (Vue 3 + Vite)

```bash
# 安装依赖
npm install

# 开发模式运行
npm run dev

# 构建生产版本
npm run build

# 运行所有测试
npm run test

# 运行单个测试文件
npm run test -- src/__tests__/components/LoginForm.spec.ts

# 运行测试并生成覆盖率
npm run test:coverage

# 代码检查
npm run lint

# 代码格式化
npm run format
```

## 项目结构

```
vuln_plat/
├── backend/                          # 后端 Spring Boot 项目
│   ├── src/main/java/com/vulnplanet/
│   │   ├── config/                   # 配置类 (Security, JWT, etc.)
│   │   ├── controller/               # REST API 控制器
│   │   ├── dto/                      # 数据传输对象
│   │   ├── entity/                   # JPA 实体类
│   │   ├── exception/                # 自定义异常
│   │   ├── repository/               # 数据访问层
│   │   ├── security/                 # 安全相关 (JWT Filter, etc.)
│   │   └── service/                  # 业务逻辑层
│   ├── src/main/resources/
│   │   ├── application.yml           # 应用配置
│   │   ├── application-dev.yml       # 开发环境配置
│   │   └── data.sql                  # 初始化数据
│   └── src/test/java/com/vulnplanet/ # 测试代码
│
├── frontend/                         # 前端 Vue 3 项目
│   ├── src/
│   │   ├── api/                      # API 请求封装
│   │   ├── assets/                   # 静态资源
│   │   ├── components/               # 公共组件
│   │   ├── composables/              # 组合式函数
│   │   ├── router/                   # 路由配置
│   │   ├── stores/                   # Pinia 状态管理
│   │   ├── types/                    # TypeScript 类型定义
│   │   ├── utils/                    # 工具函数
│   │   └── views/                    # 页面组件
│   └── src/__tests__/                # 测试文件
│
├── SPEC.md                           # 设计需求文档
└── DEV_TEST_PLAN.md                  # TDD 测试计划
```

## 代码风格指南

### 后端 (Java/Spring Boot)

#### 命名规范
- **类名**: PascalCase，如 `UserService`, `VulnerabilityController`
- **方法名**: camelCase，如 `findUserById`, `createVulnerability`
- **常量**: UPPER_SNAKE_CASE，如 `MAX_DRAFT_COUNT`
- **包名**: 全小写，如 `com.vulnplanet.service`

#### 导入顺序
```java
// 1. Java 标准库
import java.util.List;
import java.util.Optional;

// 2. 第三方库
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 3. 项目内部
import com.vulnplanet.entity.User;
import com.vulnplanet.exception.ResourceNotFoundException;
```

#### 注释规范
```java
/**
 * 用户服务类
 * 
 * @author VulnPlanet
 */
@Service
public class UserService {
    
    /**
     * 根据ID查找用户
     *
     * @param id 用户ID
     * @return 用户实体
     * @throws ResourceNotFoundException 用户不存在时抛出
     */
    public User findById(Long id) {
        // implementation
    }
}
```

#### 错误处理
```java
// 使用自定义异常
public User findById(Long id) {
    return userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
}

// 控制器异常处理
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handleResourceNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ApiResponse.error(ex.getMessage()));
    }
}
```

#### API 响应格式
```java
@Data
public class ApiResponse<T> {
    private boolean success;
    private T data;
    private String message;
    private ApiError error;
    
    public static <T> ApiResponse<T> success(T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(true);
        response.setData(data);
        return response;
    }
    
    public static <T> ApiResponse<T> error(String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setSuccess(false);
        response.setError(new ApiError(message));
        return response;
    }
}
```

### 前端 (Vue 3 + TypeScript)

#### 命名规范
- **组件文件**: PascalCase，如 `UserList.vue`, `VulnerabilityForm.vue`
- **组合式函数**: camelCase + use 前缀，如 `useAuth.ts`, `useVulnerability.ts`
- **Store 文件**: camelCase，如 `userStore.ts`, `vulnerabilityStore.ts`
- **类型文件**: camelCase，如 `types/user.ts`, `types/vulnerability.ts`

#### 组件结构
```vue
<template>
  <!-- 模板内容 -->
</template>

<script setup lang="ts">
// 1. 导入
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import type { User } from '@/types/user'

// 2. Props 和 Emits
const props = defineProps<{
  userId: number
}>()

const emit = defineEmits<{
  (e: 'update', user: User): void
}>()

// 3. 组合式 API
const router = useRouter()
const userStore = useUserStore()

// 4. 响应式状态
const loading = ref(false)
const user = ref<User | null>(null)

// 5. 计算属性
const fullName = computed(() => `${user.value?.firstName} ${user.value?.lastName}`)

// 6. 方法
const fetchUser = async () => {
  loading.value = true
  try {
    user.value = await userStore.fetchUser(props.userId)
  } finally {
    loading.value = false
  }
}

// 7. 生命周期
onMounted(() => {
  fetchUser()
})
</script>

<style scoped>
/* 组件样式 */
</style>
```

#### API 封装
```typescript
// src/api/user.ts
import request from '@/utils/request'
import type { User, ApiResponse, PaginatedResponse } from '@/types'

export const userApi = {
  getUsers: (params?: QueryParams) => 
    request.get<PaginatedResponse<User>>('/users', { params }),
  
  getUserById: (id: number) => 
    request.get<ApiResponse<User>>(`/users/${id}`),
  
  createUser: (data: CreateUserDto) => 
    request.post<ApiResponse<User>>('/users', data),
  
  updateUser: (id: number, data: UpdateUserDto) => 
    request.put<ApiResponse<User>>(`/users/${id}`, data),
  
  deleteUser: (id: number) => 
    request.delete<ApiResponse<void>>(`/users/${id}`)
}
```

## TDD 开发流程

本项目采用 **Red-Green TDD** 模式：

1. **Red**: 先编写失败的测试
2. **Green**: 编写最少代码使测试通过
3. **Refactor**: 重构代码，确保测试仍然通过

### 测试命名规范

```java
// 后端测试命名：test_[方法名]_[场景]_[预期结果]
@Test
void test_register_duplicateEmail_throwsException() {
    // given
    // when
    // then
}

@Test
void test_login_success_returnsToken() {
    // given
    // when
    // then
}

// 错误码测试命名：test_[场景]_returns_[错误码]
@Test
void test_createUser_duplicateEmail_returns_USER_002() {
    // test
}

@Test
void test_getVulnerability_notFound_returns_VULN_001() {
    // test
}
```

```typescript
// 前端测试命名: [单元] should [行为] when [条件]
describe('LoginForm', () => {
  it('should show error when email is invalid', () => {
    // test
  })
  
  it('should redirect to home on successful login', () => {
    // test
  })
})
```

## Git 提交规范

```
<type>(<scope>): <subject>

<body>

<footer>
```

### Type 类型
- `feat`: 新功能
- `fix`: 修复 Bug
- `docs`: 文档更新
- `style`: 代码格式调整
- `refactor`: 重构
- `test`: 测试相关
- `chore`: 构建/工具相关

### 示例
```
feat(user): add user registration functionality

- Add user registration API
- Add email validation
- Add password encryption

Closes #123
```

## 注意事项

1. **数据库**: 使用 H2 数据库，开发模式配置在 `application-dev.yml`
2. **认证**: JWT Token 有效期 24 小时，刷新 Token 7 天
3. **密码**: 使用 BCrypt 哈希加密
4. **API 版本**: 所有 API 以 `/api/v1` 为前缀
5. **国际化**: 第一版仅支持中文 (zh-CN)，预留英文扩展能力
6. **草稿限制**: 每个用户最多 5 个漏洞草稿
7. **审核员**: 由管理员兼任，不单独设立角色
8. **权限计算**: 用户有效权限 = min(个人角色优先级, 用户组角色优先级)
9. **文件上传**: 单文件≤10MB，支持 png/jpeg/gif/pdf/txt/zip
10. **CVSS评分**: 由提交者自评，审核员可调整
11. **错误码**: 统一使用 4 位数字错误码 (如 0301、0401)，按模块分段管理
12. **分页参数**: 统一使用 page/page_size/sort/order
13. **软删除**: 漏洞表支持软删除 (deleted_at 字段)
14. **搜索预留**: 第一版使用 LIKE 查询，代码预留搜索引擎扩展点

## 开发阶段

本项目采用分阶段开发：

1. **Demo 阶段**: 不实现认证鉴权，专注核心业务逻辑
2. **认证鉴权阶段**: Demo 完成后添加 Spring Security + JWT