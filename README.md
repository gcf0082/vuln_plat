# 漏洞星球 (VulnPlanet)

企业漏洞众测平台，参考 HackerOne 模式，提供漏洞提交、审核、管理、披露等全流程支持。

## 项目结构

```
vuln_plat/
├── backend/              # 后端 Spring Boot 项目
├── frontend/             # 前端 Vue 3 项目
├── SPEC.md              # 设计需求文档
├── API.md               # API 接口文档
├── AGENTS.md            # AI 编码代理指南
├── start.sh             # 后端启动脚本
├── stop.sh              # 后端停止脚本
├── start-frontend.sh    # 前端启动脚本
└── stop-frontend.sh     # 前端停止脚本
```

## 技术栈

### 后端
- Spring Boot 3.2 + Java 17
- H2 数据库
- JPA/Hibernate
- Spring Security (待实现)
- JWT (待实现)

### 前端
- Vue 3.5 + TypeScript
- Vite 6
- Element Plus 2.9
- Pinia 3 (状态管理)
- Vue Router 4
- Axios 1
- Vitest (测试框架)

## 当前状态

### ✅ 已实现功能
- **项目管理**: 创建、编辑、删除、列表、详情
- **漏洞管理**: 提交、编辑、删除、列表、详情
- **漏洞审核**: 审核列表、通过、拒绝
- **首页统计**: 平台概览、最近漏洞、快速入口
- **响应式布局**: 侧边栏菜单、自适应宽屏、移动端适配
- **Demo 模式**: 无需登录，默认管理员权限，所有功能开放

### 🔧 Demo 模式说明
当前为 **Demo 演示版本**，特点：
- 无需登录认证，所有页面直接访问
- 默认显示管理员身份
- 所有功能菜单可见可用
- 适合快速演示和测试

生产环境将添加：
- Spring Security + JWT 认证
- 用户注册/登录
- 角色权限控制
- 用户组管理

## 快速开始

### 启动后端

```bash
# 开发环境启动 (默认端口 8080)
./start.sh

# 自定义端口启动
PORT=9000 ./start.sh

# 指定环境启动
./start.sh prod
```

### 启动前端

```bash
# 开发模式启动 (默认端口 3000)
./start-frontend.sh

# 自定义端口启动
PORT=4000 ./start-frontend.sh

# 指定后端 API 地址
BACKEND_URL=http://localhost:9000 ./start-frontend.sh
```

### 停止服务

```bash
# 停止后端
./stop.sh

# 停止前端
./stop-frontend.sh
```

## 开发指南

### 后端开发

```bash
cd backend

# 安装依赖
mvn install

# 运行测试
mvn test

# 构建
mvn clean package

# 运行
mvn spring-boot:run
```

### 前端开发

```bash
cd frontend

# 安装依赖
npm install

# 开发模式
npm run dev

# 构建生产版本
npm run build

# 运行测试
npm test

# 代码检查
npm run lint
```

## API 文档

详见 [API.md](./API.md) 和 [api-spec.yaml](./api-spec.yaml)

## 设计文档

- [设计需求文档](./SPEC.md)
- [开发测试计划](./DEV_TEST_PLAN.md)
- [AI 编码指南](./AGENTS.md)

## 访问地址

启动成功后：
- **前端应用**: http://localhost:3000
- **后端 API**: http://localhost:8080/api/v1
- **API 文档**: http://localhost:8080/swagger-ui.html (待实现)
- **健康检查**: http://localhost:8080/api/v1/home/stats

## 测试

### 后端测试

```bash
./test.sh
```

### 前端测试

```bash
cd frontend
npm test
```

## 开发阶段

### ✅ 已完成 (Demo v1.0)

#### 后端
- ✅ 13 个数据库实体类
- ✅ 4 个 REST 控制器
- ✅ 21 个 API 端点
- ✅ 全局异常处理
- ✅ 统一响应格式
- ✅ H2 内存数据库
- ✅ 初始化测试数据
- ✅ 16 个单元测试 (全部通过)

#### 前端
- ✅ 11 个页面组件
- ✅ 侧边栏菜单布局
- ✅ 响应式设计 (宽屏/移动端)
- ✅ 5 个 API 模块封装
- ✅ Pinia 状态管理
- ✅ 8 个单元测试 (全部通过)

#### 功能模块
| 模块 | 功能 | 状态 |
|------|------|------|
| 项目管理 | 创建、编辑、删除、查看 | ✅ 完成 |
| 漏洞管理 | 提交、编辑、删除、查看 | ✅ 完成 |
| 漏洞审核 | 审核列表、通过、拒绝 | ✅ 完成 |
| 首页统计 | 数据统计、快速入口 | ✅ 完成 |
| 用户认证 | 登录、注册 | ⏸️ Demo 模式跳过 |
| 用户管理 | CRUD、角色分配 | 📋 待实现 |
| 用户组 | 创建、成员管理 | 📋 待实现 |
| 文件上传 | 附件上传 | 📋 待实现 |

### 📋 后续计划

#### v1.1 认证鉴权
- [ ] Spring Security 配置
- [ ] JWT Token 认证
- [ ] 登录/注册页面
- [ ] 路由守卫
- [ ] 权限控制

#### v1.2 用户管理
- [ ] 用户 CRUD
- [ ] 角色管理
- [ ] 用户组管理
- [ ] 组成员管理

#### v1.3 增强功能
- [ ] 文件上传
- [ ] 漏洞评论
- [ ] 漏洞状态历史
- [ ] 邮件通知
- [ ] 数据统计图表

#### v2.0 高级功能
- [ ] Elasticsearch 搜索
- [ ] 漏洞导入导出
- [ ] API 限流
- [ ] 操作日志
- [ ] MySQL/PostgreSQL

## 浏览器支持

- Chrome >= 90
- Firefox >= 90
- Safari >= 14
- Edge >= 90

## 许可证

MIT
