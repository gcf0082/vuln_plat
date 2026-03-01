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
- **后端 API**: http://localhost:8080/api/v1
- **前端应用**: http://localhost:3000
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

### ✅ 已完成
1. 后端 Demo 版本（13 个实体类，4 个控制器，21 个 API 端点）
2. 前端完整实现（11 个页面，8 个测试用例）
3. 自动化测试脚本
4. 启动/停止脚本

### 📋 待实现
1. Spring Security + JWT 认证
2. 用户管理模块
3. 用户组模块
4. 文件上传模块
5. Elasticsearch 搜索

## 浏览器支持

- Chrome >= 90
- Firefox >= 90
- Safari >= 14
- Edge >= 90

## 许可证

MIT
