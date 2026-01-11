# Design Document: Qwik Admin Dashboard

## Overview

本设计文档描述使用 Qwik 框架构建"好服务平台"管理员展示界面的技术方案。该管理员界面将作为独立的前端应用（admin-qwik），与现有的 Vue 前端（frontend）并行运行，共享同一个 Spring Boot 后端 API。

Qwik 的核心优势是"可恢复性"（Resumability）—— 服务端渲染的 HTML 可以直接在客户端恢复执行，无需重新执行组件代码，从而实现近乎即时的页面交互。

### 技术栈

- **框架**: Qwik 1.x + Qwik City（路由）
- **样式**: Tailwind CSS
- **状态管理**: Qwik 内置的 useStore/useSignal
- **HTTP 客户端**: 内置 fetch API
- **构建工具**: Vite
- **包管理**: npm

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                      Browser                                 │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Qwik Admin Dashboard                    │   │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌────────┐ │   │
│  │  │  Users   │ │ Requests │ │Responses │ │ Stats  │ │   │
│  │  │  Page    │ │  Page    │ │  Page    │ │ Page   │ │   │
│  │  └────┬─────┘ └────┬─────┘ └────┬─────┘ └───┬────┘ │   │
│  │       │            │            │           │       │   │
│  │  ┌────┴────────────┴────────────┴───────────┴────┐ │   │
│  │  │              API Service Layer                 │ │   │
│  │  │  (fetch wrapper with auth & error handling)   │ │   │
│  │  └────────────────────┬──────────────────────────┘ │   │
│  └───────────────────────┼──────────────────────────────┘   │
│                          │                                   │
└──────────────────────────┼───────────────────────────────────┘
                           │ HTTP/REST
                           ▼
┌──────────────────────────────────────────────────────────────┐
│                 Spring Boot Backend                          │
│  ┌──────────────────────────────────────────────────────┐   │
│  │                   REST API Layer                      │   │
│  │  /api/auth  /api/users  /api/service-requests  ...   │   │
│  └──────────────────────────────────────────────────────┘   │
│  ┌──────────────────────────────────────────────────────┐   │
│  │                   Service Layer                       │   │
│  └──────────────────────────────────────────────────────┘   │
│  ┌──────────────────────────────────────────────────────┐   │
│  │                   Data Layer (H2)                     │   │
│  └──────────────────────────────────────────────────────┘   │
└──────────────────────────────────────────────────────────────┘
```

### 目录结构

```
admin-qwik/
├── src/
│   ├── components/          # 可复用组件
│   │   ├── layout/
│   │   │   ├── sidebar.tsx
│   │   │   └── header.tsx
│   │   ├── ui/
│   │   │   ├── table.tsx
│   │   │   ├── card.tsx
│   │   │   ├── button.tsx
│   │   │   └── modal.tsx
│   │   └── charts/
│   │       └── pie-chart.tsx
│   ├── routes/              # 页面路由 (Qwik City)
│   │   ├── index.tsx        # 重定向到 dashboard
│   │   ├── login/
│   │   │   └── index.tsx
│   │   ├── layout.tsx       # 主布局（含侧边栏）
│   │   ├── users/
│   │   │   └── index.tsx
│   │   ├── requests/
│   │   │   └── index.tsx
│   │   ├── responses/
│   │   │   └── index.tsx
│   │   └── statistics/
│   │       └── index.tsx
│   ├── services/            # API 服务
│   │   ├── api.ts           # 基础 fetch 封装
│   │   ├── auth.ts
│   │   ├── users.ts
│   │   ├── requests.ts
│   │   ├── responses.ts
│   │   └── statistics.ts
│   ├── types/               # TypeScript 类型定义
│   │   └── index.ts
│   └── utils/               # 工具函数
│       └── format.ts
├── public/
├── package.json
├── tailwind.config.js
├── vite.config.ts
└── tsconfig.json
```

## Components and Interfaces

### API Service Interface

```typescript
// src/services/api.ts
interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data?: T;
}

interface ApiService {
  get<T>(endpoint: string, params?: Record<string, string>): Promise<ApiResponse<T>>;
  post<T>(endpoint: string, body: unknown): Promise<ApiResponse<T>>;
  put<T>(endpoint: string, body: unknown): Promise<ApiResponse<T>>;
  delete<T>(endpoint: string): Promise<ApiResponse<T>>;
}
```

### Auth Service

```typescript
// src/services/auth.ts
interface LoginRequest {
  username: string;
  password: string;
  type: 'system';  // 管理员登录固定为 system
}

interface AuthService {
  login(credentials: LoginRequest): Promise<ApiResponse<User>>;
  logout(): void;
  getCurrentUser(): User | null;
  isAuthenticated(): boolean;
}
```

### Component Interfaces

```typescript
// src/components/ui/table.tsx
interface TableColumn<T> {
  key: keyof T | string;
  label: string;
  width?: string;
  render?: (value: unknown, row: T) => JSXNode;
}

interface TableProps<T> {
  data: T[];
  columns: TableColumn<T>[];
  loading?: boolean;
  onRowClick?: (row: T) => void;
}

// src/components/ui/card.tsx
interface StatCardProps {
  title: string;
  value: number | string;
  icon?: string;
  trend?: 'up' | 'down' | 'neutral';
}

// src/components/layout/sidebar.tsx
interface NavItem {
  label: string;
  href: string;
  icon: string;
}
```

## Data Models

基于现有后端实体定义 TypeScript 类型：

```typescript
// src/types/index.ts

export interface User {
  id: number;
  username: string;
  userType: string;
  realName?: string;
  phone?: string;
  userProfile?: string;
  createTime: string;
  updateTime: string;
}

export interface Region {
  id: number;
  regionName: string;
  city: string;
  province: string;
}

export interface ServiceType {
  id: number;
  typeCode: string;
  typeName: string;
  description?: string;
}

export interface ServiceRequest {
  id: number;
  userId: number;
  regionId?: number;
  serviceType: string;
  title: string;
  description?: string;
  requiredTime?: string;
  imageFiles?: string;
  videoFiles?: string;
  status: number;
  createTime: string;
  updateTime: string;
  // 关联字段
  user?: User;
  region?: Region;
  regionName?: string;
  city?: string;
  province?: string;
  realName?: string;
  phone?: string;
  currentStatus?: string;
}

export interface ServiceResponse {
  id: number;
  requestId: number;
  userId: number;
  description?: string;
  imageFiles?: string;
  videoFiles?: string;
  status: number;
  createTime: string;
  updateTime: string;
  // 关联字段
  request?: ServiceRequest;
  user?: User;
  realName?: string;
  phone?: string;
  username?: string;
  title?: string;
}

export interface SuccessfulService {
  id: number;
  requestId: number;
  requestUserId: number;
  responseId: number;
  responseUserId: number;
  acceptDate: string;
}

// 统计数据类型
export interface StatsSummary {
  totalUsers: number;
  totalRequests: number;
  totalResponses: number;
  successfulServices: number;
}

export interface MonthlyStats {
  month: string;
  requestCount: number;
  responseCount: number;
  successCount: number;
}

export interface RegionStats {
  province: string;
  city?: string;
  regionName?: string;
  count: number;
}

export interface ServiceTypeStats {
  serviceType: string;
  count: number;
  percentage: number;
}
```



## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

Based on the acceptance criteria analysis, the following correctness properties have been identified:

### Property 1: User List Display Completeness
*For any* user data returned from the API, the rendered user list row SHALL contain the username, real name, phone, user type, and creation time fields.
**Validates: Requirements 1.1**

### Property 2: User Input Validation
*For any* user edit form submission, if the phone field contains a value that does not match the pattern `^1[3-9]\d{9}$`, the form SHALL reject the submission and display a validation error.
**Validates: Requirements 1.3**

### Property 3: Pagination Threshold
*For any* data list with more than 20 items, the component SHALL render pagination controls including page number buttons and page size selector.
**Validates: Requirements 1.4**

### Property 4: Service Request List Display Completeness
*For any* service request data returned from the API, the rendered list row SHALL contain the title, service type, region, status, and creation time fields.
**Validates: Requirements 2.1**

### Property 5: Filter Result Consistency
*For any* filter criteria (status, region, or service type) applied to the service requests list, all displayed items SHALL match the selected filter value.
**Validates: Requirements 2.2**

### Property 6: Status Update Reflection
*For any* status change operation on a service request, after the API call succeeds, the displayed status value SHALL equal the newly set status value.
**Validates: Requirements 2.4**

### Property 7: Service Response List Display Completeness
*For any* service response data returned from the API, the rendered list row SHALL contain the associated request title, responder name, status, and creation time fields.
**Validates: Requirements 3.1**

### Property 8: Response Filter Consistency
*For any* status filter applied to the service responses list, all displayed responses SHALL have a status matching the selected filter value.
**Validates: Requirements 3.3**

### Property 9: Date Range Statistics Filtering
*For any* date range selection, all statistics data displayed SHALL represent records within the selected start and end dates.
**Validates: Requirements 4.2**

### Property 10: Authentication Guard
*For any* protected route access attempt without valid authentication, the system SHALL redirect to the login page.
**Validates: Requirements 6.1**

### Property 11: Loading State Display
*For any* API data fetch operation, while the request is pending, the component SHALL display a loading indicator.
**Validates: Requirements 7.3**

## Error Handling

### API Error Handling Strategy

```typescript
// src/services/api.ts
interface ApiError {
  code: string;
  message: string;
  details?: unknown;
}

// 错误处理流程
// 1. 网络错误 -> 显示 "网络连接失败，请检查网络"
// 2. 401 未授权 -> 清除 session，重定向到登录页
// 3. 403 禁止访问 -> 显示 "无权限访问"
// 4. 404 未找到 -> 显示 "请求的资源不存在"
// 5. 500 服务器错误 -> 显示 "服务器错误，请稍后重试"
// 6. 业务错误 (success: false) -> 显示 message 字段内容
```

### 组件级错误边界

```typescript
// 使用 Qwik 的 useErrorBoundary 处理组件渲染错误
// 显示友好的错误提示，并提供重试按钮
```

### 表单验证错误

- 实时验证：输入时即时反馈
- 提交验证：提交前完整校验
- 错误信息：在对应字段下方显示红色提示文字

## Testing Strategy

### 测试框架选择

- **单元测试**: Vitest（与 Vite 集成良好）
- **属性测试**: fast-check（JavaScript 属性测试库）
- **组件测试**: Qwik Testing Library

### 单元测试覆盖

1. **API 服务层**
   - 测试请求构建和响应解析
   - 测试错误处理逻辑
   - 测试认证 token 注入

2. **工具函数**
   - 日期格式化函数
   - 状态码转换函数
   - 分页计算函数

3. **验证函数**
   - 手机号验证
   - 必填字段验证

### 属性测试要求

- 使用 fast-check 库进行属性测试
- 每个属性测试运行至少 100 次迭代
- 每个属性测试必须用注释标注对应的设计文档属性编号
- 格式: `// **Feature: qwik-admin-dashboard, Property {number}: {property_text}**`

### 属性测试示例

```typescript
import { fc } from 'fast-check';
import { describe, it, expect } from 'vitest';

// **Feature: qwik-admin-dashboard, Property 2: User Input Validation**
describe('Phone validation property', () => {
  it('should reject invalid phone numbers', () => {
    fc.assert(
      fc.property(
        fc.string().filter(s => !/^1[3-9]\d{9}$/.test(s)),
        (invalidPhone) => {
          const result = validatePhone(invalidPhone);
          return result === false;
        }
      ),
      { numRuns: 100 }
    );
  });
});

// **Feature: qwik-admin-dashboard, Property 3: Pagination Threshold**
describe('Pagination threshold property', () => {
  it('should show pagination when items > 20', () => {
    fc.assert(
      fc.property(
        fc.integer({ min: 21, max: 1000 }),
        (itemCount) => {
          const showPagination = shouldShowPagination(itemCount, 20);
          return showPagination === true;
        }
      ),
      { numRuns: 100 }
    );
  });
});
```

### 测试文件组织

```
admin-qwik/
├── src/
│   ├── services/
│   │   ├── api.ts
│   │   └── api.test.ts
│   ├── utils/
│   │   ├── format.ts
│   │   ├── format.test.ts
│   │   ├── validation.ts
│   │   └── validation.test.ts
│   └── components/
│       └── ui/
│           ├── table.tsx
│           └── table.test.tsx
└── tests/
    └── properties/
        ├── validation.property.test.ts
        ├── pagination.property.test.ts
        └── filtering.property.test.ts
```
