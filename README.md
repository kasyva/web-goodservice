# 好服务平台项目

一个基于Spring Boot和Vue的全栈服务需求匹配平台。

## 项目结构

- `backend/`: Spring Boot后端服务
- `frontend/`: Vue 3前端应用

## 功能特性

### 用户功能
- 用户注册和登录
- 个人信息管理
- 发布"我需要"服务需求
- 响应"我服务"服务需求
- 查看服务需求列表
- 统计分析功能

### 管理员功能
- 查看所有用户
- 查看服务需求
- 查看服务响应
- 统计分析

## 技术栈

### 后端
- Spring Boot 3.5.7
- MyBatis
- H2数据库
- Maven

### 前端
- Vue 3
- Element Plus
- Axios
- Vue Router
- ECharts

## 快速开始

### 启动后端

```bash
cd backend
./mvnw spring-boot:run
```

后端服务将在 http://localhost:8080 启动

### 启动前端

首先安装依赖：

```bash
cd frontend
npm install
```

然后启动开发服务器：

```bash
npm run serve
```

前端应用将在 http://localhost:8081 启动（Vue CLI自动配置端口）

## 默认账户

### 管理员账户
- 用户名: admin
- 密码: admin

### 测试用户
- 用户名: user001
- 密码: user001

## API接口

### 认证相关
- POST `/api/auth/login` - 用户登录
- POST `/api/auth/register` - 用户注册

### 用户相关
- GET `/api/users/{id}` - 获取用户信息
- PUT `/api/users/{id}` - 更新用户信息
- GET `/api/users/admins` - 获取所有用户（管理员）

### 服务需求相关
- GET `/api/service-requests` - 获取所有需求
- GET `/api/service-requests/{id}` - 获取需求详情
- POST `/api/service-requests` - 创建需求
- PUT `/api/service-requests/{id}` - 更新需求
- DELETE `/api/service-requests/{id}` - 删除需求

### 服务响应相关
- GET `/api/service-responses/request/{requestId}` - 获取需求的所有响应
- GET `/api/service-responses/user/{userId}` - 获取用户的所有响应
- POST `/api/service-responses` - 提交响应
- PUT `/api/service-responses/{id}` - 更新响应
- DELETE `/api/service-responses/{id}` - 删除响应

### 地域和服务类型
- GET `/api/regions` - 获取所有地域
- GET `/api/service-types` - 获取所有服务类型

### 统计分析
- GET `/api/statistics/successful-services` - 获取成功服务列表
- GET `/api/statistics/monthly` - 按月统计
- GET `/api/statistics/by-region` - 按地域统计

## 数据库表结构

- `users`: 用户表
- `regions`: 地域表
- `service_types`: 服务类型表
- `service_requests`: 服务需求表
- `service_responses`: 服务响应表
- `successful_services`: 成功服务表

## 开发说明

1. H2数据库文件位于 `backend/data/testdb.mv.db`
2. 数据库schema和初始数据在 `backend/src/main/resources/schema.sql` 和 `data.sql`
3. 前端路由配置在 `frontend/src/router/index.js`
4. API配置在 `frontend/src/axios.js`

## 许可证

MIT


