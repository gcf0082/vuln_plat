# 漏洞星球前端 (VulnPlanet Frontend)

漏洞星球企业漏洞众测平台的前端应用。

## 技术栈

- **框架**: Vue 3.5 + TypeScript
- **构建工具**: Vite 6
- **UI 组件库**: Element Plus 2.9
- **状态管理**: Pinia 3
- **路由**: Vue Router 4
- **HTTP 客户端**: Axios 1
- **测试框架**: Vitest + Vue Test Utils

## 开发环境要求

- Node.js 18+
- npm 9+

## 开发指南

### 安装依赖

```bash
npm install
```

### 启动开发服务器

```bash
npm run dev
```

开发服务器将在 http://localhost:3000 启动，并代理 API 请求到后端 http://localhost:8080

### 构建生产版本

```bash
npm run build
```

构建产物将输出到 `dist/` 目录。

### 预览生产构建

```bash
npm run preview
```

### 运行测试

```bash
# 运行所有测试
npm run test

# 运行测试并生成覆盖率报告
npm run test:coverage

# 运行单个测试文件
npm run test -- src/__tests__/views/Home.spec.ts
```

## 项目结构

```
frontend/
├── src/
│   ├── api/                      # API 请求封装
│   ├── components/               # 公共组件
│   ├── router/                   # 路由配置
│   ├── stores/                   # Pinia 状态管理
│   ├── types/                    # TypeScript 类型定义
│   ├── utils/                    # 工具函数
│   ├── views/                    # 页面组件
│   ├── __tests__/                # 测试文件
│   ├── App.vue                   # 根组件
│   └── main.ts                   # 入口文件
├── index.html
├── package.json
├── tsconfig.json
├── vite.config.ts
└── vitest.config.ts
```

## 路由配置

| 路径 | 名称 | 组件 | 权限 |
|------|------|------|------|
| `/` | Home | Home.vue | 公开 |
| `/login` | Login | Login.vue | 公开 |
| `/register` | Register | Register.vue | 公开 |
| `/projects` | Projects | Projects.vue | 公开 |
| `/projects/:id` | ProjectDetail | ProjectDetail.vue | 公开 |
| `/vulnerabilities` | Vulnerabilities | Vulnerabilities.vue | 公开 |
| `/vulnerabilities/:id` | VulnerabilityDetail | VulnerabilityDetail.vue | 公开 |
| `/vulnerabilities/create` | CreateVulnerability | VulnerabilityForm.vue | 需登录 |
| `/reviews` | Reviews | Reviews.vue | 需管理员 |
| `/my-vulnerabilities` | MyVulnerabilities | MyVulnerabilities.vue | 需登录 |
| `/profile` | Profile | Profile.vue | 需登录 |

## API 代理配置

开发环境下，所有 `/api` 请求将代理到后端服务器：

```typescript
// vite.config.ts
server: {
  port: 3000,
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

## 浏览器支持

- Chrome >= 90
- Firefox >= 90
- Safari >= 14
- Edge >= 90

## 许可证

MIT
