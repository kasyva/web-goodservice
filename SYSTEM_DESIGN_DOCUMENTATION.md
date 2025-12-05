# 社区互助服务平台 - 系统设计与交互说明

## 目录

1. [系统架构概览](#系统架构概览)
2. [后端设计](#后端设计)
3. [数据库设计](#数据库设计)
4. [前端设计](#前端设计)
5. [前后端交互流程](#前后端交互流程)
6. [启动与部署](#启动与部署)

---

## 系统架构概览

### 技术栈

**后端**
- Spring Boot 3.5.7
- MyBatis（数据持久化）
- H2 Database（嵌入式数据库）
- Maven（项目管理）
- Java 17

**前端**
- Vue 3（组合式 API）
- Element Plus（UI 组件库）
- Axios（HTTP 客户端）
- Vite（构建工具）

### 系统架构图

```
┌─────────────────────────────────────────────────────────────┐
│                         用户浏览器                            │
│                    (http://localhost:5173)                   │
└────────────────────────┬────────────────────────────────────┘
                         │ HTTP/HTTPS
                         │ Axios 请求
                         ↓
┌─────────────────────────────────────────────────────────────┐
│                      前端服务 (Vue 3)                         │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │ MyRequests   │  │ MyServices   │  │ AllRequests  │      │
│  │   Page       │  │    Page      │  │    Page      │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
│         │                  │                  │              │
│         └──────────────────┴──────────────────┘              │
│                            │                                 │
│                    ┌───────▼────────┐                        │
│                    │  Axios Client  │                        │
│                    └───────┬────────┘                        │
└────────────────────────────┼────────────────────────────────┘
                             │ REST API
                             │ (http://localhost:8080/api)
                             ↓
┌─────────────────────────────────────────────────────────────┐
│                   后端服务 (Spring Boot)                      │
│  ┌─────────────────────────────────────────────────────────┐│
│  │              Controller 层 (控制器)                       ││
│  │  ┌──────────────────┐  ┌──────────────────┐            ││
│  │  │ ServiceRequest   │  │ ServiceResponse  │            ││
│  │  │   Controller     │  │   Controller     │            ││
│  │  └────────┬─────────┘  └────────┬─────────┘            ││
│  └───────────┼─────────────────────┼──────────────────────┘│
│              │                     │                        │
│  ┌───────────▼─────────────────────▼──────────────────────┐│
│  │              Service 层 (业务逻辑)                       ││
│  │  ┌──────────────────┐  ┌──────────────────┐            ││
│  │  │ ServiceRequest   │  │ ServiceResponse  │            ││
│  │  │    Service       │  │    Service       │            ││
│  │  └────────┬─────────┘  └────────┬─────────┘            ││
│  └───────────┼─────────────────────┼──────────────────────┘│
│              │                     │                        │
│  ┌───────────▼─────────────────────▼──────────────────────┐│
│  │              Mapper 层 (数据访问)                        ││
│  │  ┌──────────────────┐  ┌──────────────────┐            ││
│  │  │ ServiceRequest   │  │ ServiceResponse  │            ││
│  │  │    Mapper        │  │    Mapper        │            ││
│  │  └────────┬─────────┘  └────────┬─────────┘            ││
│  └───────────┼─────────────────────┼──────────────────────┘│
│              │                     │                        │
│  ┌───────────▼─────────────────────▼──────────────────────┐│
│  │              Entity 层 (实体类)                          ││
│  │  ┌──────────────────┐  ┌──────────────────┐            ││
│  │  │ ServiceRequest   │  │ ServiceResponse  │            ││
│  │  └──────────────────┘  └──────────────────┘            ││
│  └──────────────────────────────────────────────────────────┘│
└────────────────────────────┬────────────────────────────────┘
                             │ JDBC / MyBatis
                             ↓
┌─────────────────────────────────────────────────────────────┐
│                    H2 Database (嵌入式)                       │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │   users      │  │service_      │  │service_      │      │
│  │   表         │  │requests 表   │  │responses 表  │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
│                                                              │
│  文件位置: ./backend/data/testdb.mv.db                       │
└─────────────────────────────────────────────────────────────┘
```

---

## 后端设计

### 1. 后端启动流程

#### 1.1 启动入口

```java
// BackendApplication.java
@SpringBootApplication
public class BackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(BackendApplication.class, args);
    }
}
```

#### 1.2 启动顺序

```
1. JVM 启动
   ↓
2. Spring Boot 初始化
   ├─ 加载 application.properties 配置
   ├─ 扫描组件 (@Component, @Service, @Controller, @Mapper)
   └─ 初始化 Bean 容器
   ↓
3. 数据源初始化
   ├─ 检查数据库文件是否存在
   │  └─ 不存在: 执行 schema.sql → data.sql
   │  └─ 存在: 直接连接
   ├─ 创建 HikariCP 连接池
   └─ 初始化 MyBatis SqlSessionFactory
   ↓
4. Web 容器启动
   ├─ 初始化 Tomcat (端口 8080)
   ├─ 注册 Controller 路由
   └─ 配置 CORS、Jackson 等
   ↓
5. 启动完成
   └─ 监听 http://localhost:8080
```

#### 1.3 配置文件详解

```properties
# application.properties

# 数据源配置
spring.datasource.url=jdbc:h2:file:./data/testdb
# 说明：
# - jdbc:h2:file: 表示使用文件模式的 H2 数据库
# - ./data/testdb 是数据库文件路径（相对于项目根目录）
# - 实际文件：./data/testdb.mv.db

spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# H2 控制台配置
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
# 访问地址：http://localhost:8080/h2-console

# 数据库初始化
spring.sql.init.mode=always
# 说明：
# - always: 总是执行初始化脚本（但只在数据库不存在时生效）
# - never: 不执行初始化脚本

spring.sql.init.schema-locations=classpath:schema.sql
spring.sql.init.data-locations=classpath:data.sql
# 说明：
# - schema.sql: 创建表结构
# - data.sql: 插入初始数据

# MyBatis 配置
mybatis.configuration.map-underscore-to-camel-case=true
# 说明：数据库字段 user_name 自动映射到 Java 属性 userName

# 服务器配置
server.port=8080
```

### 2. 分层架构设计

#### 2.1 Controller 层（控制器层）

**职责**：
- 接收 HTTP 请求
- 参数验证
- 调用 Service 层
- 返回 HTTP 响应

**示例**：

```java
@RestController
@RequestMapping("/api/service-requests")
@CrossOrigin(origins = "*")
public class ServiceRequestController {
    
    @Autowired
    private ServiceRequestService service;
    
    // GET /api/service-requests - 获取所有需求
    @GetMapping
    public Result<List<ServiceRequest>> getAllRequests() {
        List<ServiceRequest> list = service.getAllRequests();
        return Result.success(list);
    }
    
    // POST /api/service-requests - 创建新需求
    @PostMapping
    public Result<ServiceRequest> createRequest(@RequestBody ServiceRequest request) {
        // 1. 接收前端 JSON 数据
        // 2. 自动反序列化为 ServiceRequest 对象
        // 3. 调用 Service 层处理业务逻辑
        ServiceRequest created = service.createRequest(request);
        // 4. 返回统一格式的响应
        return Result.success(created);
    }
}
```

**设计思路**：
- 使用 `@RestController` 自动将返回值序列化为 JSON
- 使用 `@RequestBody` 自动将 JSON 反序列化为对象
- 统一返回 `Result<T>` 格式，包含 success、message、data
- 使用 `@CrossOrigin` 解决跨域问题

#### 2.2 Service 层（业务逻辑层）

**职责**：
- 业务逻辑处理
- 事务管理
- 调用 Mapper 层
- 数据转换和验证

**示例**：

```java
@Service
public class ServiceRequestService {
    
    @Autowired
    private ServiceRequestMapper mapper;
    
    public List<ServiceRequest> getAllRequests() {
        // 1. 调用 Mapper 层获取数据
        List<ServiceRequest> list = mapper.findAll();
        
        // 2. 业务逻辑处理（如果需要）
        // - 数据过滤
        // - 数据转换
        // - 权限检查
        
        // 3. 返回结果
        return list;
    }
    
    @Transactional  // 事务管理
    public ServiceRequest createRequest(ServiceRequest request) {
        // 1. 业务验证
        if (request.getTitle() == null || request.getTitle().isEmpty()) {
            throw new IllegalArgumentException("标题不能为空");
        }
        
        // 2. 设置默认值
        request.setCurrentStatus(0);  // 待接受
        
        // 3. 调用 Mapper 层插入数据
        mapper.insert(request);
        
        // 4. 返回插入后的对象（包含自动生成的 ID）
        return request;
    }
}
```

**设计思路**：
- 使用 `@Service` 标记为服务层组件
- 使用 `@Transactional` 管理事务
- 封装业务逻辑，Controller 层只负责接收和返回
- 异常处理和数据验证

#### 2.3 Mapper 层（数据访问层）

**职责**：
- 数据库 CRUD 操作
- SQL 语句定义
- 结果集映射

**示例**：

```java
@Mapper
public interface ServiceRequestMapper {
    
    // 查询所有需求（带 JOIN）
    @Select("SELECT sr.*, u.real_name, u.phone, u.username, " +
            "r.region_name, r.city, r.province " +
            "FROM service_requests sr " +
            "LEFT JOIN users u ON sr.user_id = u.id " +
            "LEFT JOIN regions r ON sr.region_id = r.id " +
            "ORDER BY sr.create_time DESC")
    List<ServiceRequest> findAll();
    
    // 插入新需求
    @Insert("INSERT INTO service_requests " +
            "(user_id, region_id, service_type, title, description, " +
            "required_time, image_files, video_files, status) " +
            "VALUES (#{userId}, #{regionId}, #{serviceType}, #{title}, " +
            "#{description}, #{requiredTime}, #{imageFiles}, " +
            "#{videoFiles}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ServiceRequest request);
    
    // 更新需求
    @Update("UPDATE service_requests SET " +
            "title = #{title}, description = #{description}, " +
            "required_time = #{requiredTime}, " +
            "image_files = #{imageFiles}, video_files = #{videoFiles}, " +
            "update_time = CURRENT_TIMESTAMP " +
            "WHERE id = #{id} AND status = 0")
    int update(ServiceRequest request);
    
    // 删除需求
    @Delete("DELETE FROM service_requests WHERE id = #{id} AND status = 0")
    int delete(Integer id);
}
```

**设计思路**：
- 使用 MyBatis 注解式 SQL（@Select, @Insert, @Update, @Delete）
- 使用 `@Options(useGeneratedKeys = true)` 自动获取主键
- 使用 LEFT JOIN 关联查询，减少 N+1 查询问题
- 参数使用 `#{}` 防止 SQL 注入

#### 2.4 Entity 层（实体类层）

**职责**：
- 数据模型定义
- 数据库表映射
- 业务对象封装

**示例**：

```java
public class ServiceRequest {
    // 基本字段（对应数据库表）
    private Integer id;
    private Integer userId;
    private Integer regionId;
    private String serviceType;
    private String title;
    private String description;
    private LocalDateTime requiredTime;  // 需求时间
    private String imageFiles;
    private String videoFiles;
    private Integer status;
    private Integer currentStatus;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 关联字段（通过 JOIN 获取）
    private String realName;      // 用户真实姓名
    private String phone;         // 用户电话
    private String username;      // 用户名
    private String regionName;    // 地域名称
    private String city;          // 城市
    private String province;      // 省份
    
    // Getter 和 Setter 方法
    // ...
}
```

**设计思路**：
- 使用驼峰命名（Java 规范）
- 包含数据库字段和关联字段
- 使用 `LocalDateTime` 处理日期时间
- 提供完整的 Getter/Setter

### 3. 数据库交互逻辑

#### 3.1 连接池管理

```
应用启动
↓
HikariCP 连接池初始化
├─ 创建 10 个数据库连接（默认）
└─ 连接保持活跃
↓
请求到来
├─ 从连接池获取连接
├─ 执行 SQL
├─ 返回连接到池
└─ 连接可复用
```

#### 3.2 MyBatis 执行流程

```
Controller 调用 Mapper 方法
↓
MyBatis 拦截方法调用
↓
1. 解析 SQL 注解
   ├─ 替换 #{} 参数为 ?
   └─ 生成 PreparedStatement
↓
2. 参数绑定
   ├─ 将 Java 对象属性映射到 SQL 参数
   └─ 类型转换（LocalDateTime → TIMESTAMP）
↓
3. 执行 SQL
   ├─ 从连接池获取连接
   ├─ 执行 PreparedStatement
   └─ 返回连接
↓
4. 结果映射
   ├─ ResultSet → Java 对象
   ├─ 下划线转驼峰（user_name → userName）
   └─ 类型转换（TIMESTAMP → LocalDateTime）
↓
5. 返回结果
   └─ List<ServiceRequest> 或单个对象
```

#### 3.3 事务管理

```java
@Transactional
public void updateRequestAndCreateResponse(
    ServiceRequest request, 
    ServiceResponse response
) {
    // 开始事务
    try {
        // 1. 更新需求状态
        requestMapper.updateStatus(request.getId(), 1);
        
        // 2. 创建服务响应
        responseMapper.insert(response);
        
        // 提交事务
    } catch (Exception e) {
        // 回滚事务
        throw e;
    }
}
```

**事务流程**：
```
方法调用
↓
@Transactional 拦截
↓
开始事务（BEGIN）
↓
执行业务逻辑
├─ 成功：提交事务（COMMIT）
└─ 失败：回滚事务（ROLLBACK）
```

### 4. 配置与工具类

#### 4.1 CORS 配置

```java
@Configuration
public class CorsConfig implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://localhost:5173")
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
```

#### 4.2 Jackson 配置（日期时间处理）

```java
@Configuration
public class JacksonConfig {
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        
        // Java 8 日期时间支持
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        
        // LocalDateTime 序列化格式
        javaTimeModule.addSerializer(
            LocalDateTime.class,
            new LocalDateTimeSerializer(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            )
        );
        
        // LocalDateTime 反序列化格式
        javaTimeModule.addDeserializer(
            LocalDateTime.class,
            new LocalDateTimeDeserializer(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            )
        );
        
        mapper.registerModule(javaTimeModule);
        return mapper;
    }
}
```

**作用**：
- 前端发送：`"2025-12-05 14:00:00"` → 后端接收：`LocalDateTime`
- 后端返回：`LocalDateTime` → 前端接收：`"2025-12-05 14:00:00"`

---

## 数据库设计

### 1. 数据库初始化流程

```
后端启动
↓
检查数据库文件
├─ 文件不存在
│  ↓
│  执行 schema.sql
│  ├─ DROP TABLE IF EXISTS (清理旧表)
│  ├─ CREATE TABLE users
│  ├─ CREATE TABLE regions
│  ├─ CREATE TABLE service_types
│  ├─ CREATE TABLE service_requests
│  └─ CREATE TABLE service_responses
│  ↓
│  执行 data.sql
│  ├─ INSERT INTO users (初始用户)
│  ├─ INSERT INTO regions (地域信息)
│  └─ INSERT INTO service_types (服务类型)
│  ↓
│  创建数据库文件
│  └─ ./data/testdb.mv.db
│
└─ 文件已存在
   └─ 直接连接，不执行初始化脚本
```

### 2. 核心表结构

#### 2.1 users 表（用户表）

```sql
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    user_type VARCHAR(20),
    real_name VARCHAR(50),
    phone VARCHAR(20),
    user_profile TEXT,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

**字段说明**：
- `id`: 主键，自增
- `username`: 用户名，唯一
- `user_type`: 用户类型（普通用户/系统管理员）
- `real_name`: 真实姓名
- `create_time`: 自动记录创建时间
- `update_time`: 自动更新修改时间

#### 2.2 service_requests 表（服务需求表）

```sql
CREATE TABLE service_requests (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    region_id INT,
    service_type VARCHAR(50),
    title VARCHAR(200) NOT NULL,
    description TEXT,
    required_time TIMESTAMP,           -- 需求时间
    image_files TEXT,
    video_files TEXT,
    status INT DEFAULT 0,
    current_status INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (region_id) REFERENCES regions(id)
);
```

**字段说明**：
- `user_id`: 外键，关联 users 表
- `region_id`: 外键，关联 regions 表
- `required_time`: **需求具体时间**（新增字段）
- `status`: 需求状态（0=待接受, 1=已接受, 2=已完成）
- `current_status`: 当前状态

#### 2.3 service_responses 表（服务响应表）

```sql
CREATE TABLE service_responses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    request_id INT NOT NULL,
    user_id INT NOT NULL,
    description TEXT,
    image_files TEXT,
    video_files TEXT,
    status INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (request_id) REFERENCES service_requests(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

**字段说明**：
- `request_id`: 外键，关联 service_requests 表
- `user_id`: 响应用户 ID
- `status`: 响应状态（0=待接受, 1=已接受）

### 3. 表关系图

```
┌─────────────┐
│   users     │
│  (用户表)    │
└──────┬──────┘
       │ 1
       │
       │ N
┌──────▼──────────────┐
│ service_requests    │
│   (服务需求表)       │
└──────┬──────────────┘
       │ 1
       │
       │ N
┌──────▼──────────────┐
│ service_responses   │
│   (服务响应表)       │
└─────────────────────┘

关系说明：
- 一个用户可以发布多个需求
- 一个需求可以有多个响应
- 一个用户可以响应多个需求
```

### 4. 关键查询逻辑

#### 4.1 获取需求列表（带用户和地域信息）

```sql
SELECT 
    sr.*,                    -- 需求的所有字段
    u.real_name,            -- 用户真实姓名
    u.phone,                -- 用户电话
    u.username,             -- 用户名
    r.region_name,          -- 地域名称
    r.city,                 -- 城市
    r.province              -- 省份
FROM service_requests sr
LEFT JOIN users u ON sr.user_id = u.id
LEFT JOIN regions r ON sr.region_id = r.id
ORDER BY sr.create_time DESC;
```

**优势**：
- 一次查询获取所有关联数据
- 避免 N+1 查询问题
- 减少网络往返

#### 4.2 获取服务响应（带需求时间）

```sql
SELECT 
    sr.*,                    -- 响应的所有字段
    u.real_name,            -- 响应用户信息
    u.phone,
    u.username,
    req.title,              -- 需求标题
    req.required_time       -- 需求时间（关键！）
FROM service_responses sr
LEFT JOIN users u ON sr.user_id = u.id
LEFT JOIN service_requests req ON sr.request_id = req.id
WHERE sr.user_id = ?
ORDER BY sr.create_time DESC;
```

**设计思路**：
- 通过 `request_id` 关联到需求表
- 获取需求的 `required_time` 字段
- 前端可以直接显示需求时间

---

## 前端设计

### 1. 项目结构

```
frontend/
├── src/
│   ├── views/              # 页面组件
│   │   ├── MyRequestsPage.vue      # 我需要（发布的需求）
│   │   ├── MyServicesPage.vue      # 我服务（接受的服务）
│   │   └── AllRequestsPage.vue     # 所有需求
│   ├── components/         # 公共组件
│   │   ├── ColumnSearch.vue        # 列搜索组件
│   │   └── RegionFilter.vue        # 地域筛选组件
│   ├── axios.js           # Axios 配置
│   ├── App.vue            # 根组件
│   └── main.js            # 入口文件
├── package.json
└── vite.config.js
```

### 2. Axios 配置

```javascript
// axios.js
import axios from 'axios';

const instance = axios.create({
  baseURL: 'http://localhost:8080/api',  // 后端 API 地址
  timeout: 10000,                         // 超时时间
  headers: {
    'Content-Type': 'application/json'
  }
});

// 请求拦截器
instance.interceptors.request.use(
  config => {
    // 添加 token（如果有）
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  error => Promise.reject(error)
);

// 响应拦截器
instance.interceptors.response.use(
  response => response,
  error => {
    // 统一错误处理
    if (error.response?.status === 401) {
      // 未授权，跳转登录
    }
    return Promise.reject(error);
  }
);

export default instance;
```

### 3. 页面设计

#### 3.1 MyServicesPage.vue（我服务页面）

**功能**：
1. **需求列表**标签页：显示所有可接受的需求
2. **我的服务**标签页：显示我已接受的服务

**核心逻辑**：

```vue
<script setup>
import { ref, computed, watch, onMounted } from 'vue';
import axios from '../axios';

// 状态管理
const activeTab = ref('all-responses');  // 当前标签页
const requests = ref([]);                 // 所有需求
const responses = ref([]);                // 我的服务响应
const loading = ref(false);

// 加载所有需求
const loadRequests = async () => {
  loading.value = true;
  try {
    const response = await axios.get('/service-requests');
    if (response.data.success) {
      requests.value = response.data.data;
    }
  } finally {
    loading.value = false;
  }
};

// 加载我的服务响应
const loadResponses = async () => {
  loading.value = true;
  try {
    const user = JSON.parse(localStorage.getItem('user'));
    const response = await axios.get(`/service-responses/user/${user.id}`);
    if (response.data.success) {
      responses.value = response.data.data;
    }
  } finally {
    loading.value = false;
  }
};

// 监听标签页切换
watch(activeTab, (newTab) => {
  if (newTab === 'my-responses') {
    // 切换到"我的服务"时，重新加载数据
    loadResponses();
    loadRequests();  // 也加载需求数据，用于匹配需求时间
  }
});

// 筛选后的数据（我的服务）
const filterMyTableData = computed(() => {
  let list = responses.value;
  
  // 补充需求时间（通过 requestId 匹配）
  list = list.map(response => {
    if (response.requiredTime !== undefined) {
      return response;  // 后端已返回
    }
    
    // 前端补充：从 requests 中查找
    const matchedRequest = requests.value.find(
      req => req.id === response.requestId
    );
    return {
      ...response,
      requiredTime: matchedRequest?.requiredTime || null
    };
  });
  
  // 应用筛选条件...
  
  // 排序：今天和未来的优先，已过期的放最后
  list.sort((a, b) => {
    const now = new Date();
    const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
    
    const timeA = a.requiredTime ? new Date(a.requiredTime) : new Date(0);
    const timeB = b.requiredTime ? new Date(b.requiredTime) : new Date(0);
    
    const isExpiredA = timeA < today;
    const isExpiredB = timeB < today;
    
    // 未过期的排前面
    if (isExpiredA && !isExpiredB) return 1;
    if (!isExpiredA && isExpiredB) return -1;
    
    // 都未过期：按时间升序
    if (!isExpiredA && !isExpiredB) {
      return timeA.getTime() - timeB.getTime();
    }
    
    // 都过期：按时间降序
    return timeB.getTime() - timeA.getTime();
  });
  
  return list;
});

// 页面加载时初始化
onMounted(() => {
  loadRequests();
  loadResponses();
});
</script>
```

**设计思路**：
1. **双重数据源**：同时加载 requests 和 responses
2. **数据补充**：前端通过 requestId 匹配需求时间
3. **智能排序**：今天和未来的需求优先显示
4. **标签页刷新**：切换标签时自动重新加载数据

#### 3.2 数据流转

```
用户操作
↓
Vue 组件方法调用
↓
Axios 发送 HTTP 请求
↓
后端 Controller 接收
↓
Service 层处理
↓
Mapper 层查询数据库
↓
返回数据
↓
Axios 接收响应
↓
Vue 响应式更新
↓
页面自动刷新
```

### 4. 关键功能实现

#### 4.1 需求时间显示

**问题**：service_responses 表没有 required_time 字段

**解决方案**：
1. **后端方案**：通过 JOIN 查询获取
2. **前端方案**：通过 requestId 匹配

```javascript
// 前端补充逻辑
const enrichedResponses = responses.value.map(response => {
  // 查找对应的需求
  const request = requests.value.find(r => r.id === response.requestId);
  
  // 补充需求时间
  return {
    ...response,
    requiredTime: request?.requiredTime || null
  };
});
```

#### 4.2 智能排序

```javascript
// 排序规则
list.sort((a, b) => {
  const today = new Date().setHours(0, 0, 0, 0);
  const timeA = new Date(a.requiredTime || 0);
  const timeB = new Date(b.requiredTime || 0);
  
  const isExpiredA = timeA < today;
  const isExpiredB = timeB < today;
  
  // 1. 未过期的排在前面
  if (isExpiredA !== isExpiredB) {
    return isExpiredA ? 1 : -1;
  }
  
  // 2. 同类型按时间排序
  return isExpiredA 
    ? timeB - timeA  // 过期的：最近的在前
    : timeA - timeB; // 未过期的：最早的在前
});
```

#### 4.3 日期时间格式化

```javascript
// 完整格式：yyyy-MM-dd HH:mm:ss
const formatTime = (value) => {
  if (!value) return "";
  return String(value).replace("T", " ").split(".")[0];
};

// 简短格式：yyyy-MM-dd HH:mm
const formatTimeShort = (value) => {
  if (!value) return "";
  const str = String(value).replace("T", " ");
  const fullTime = str.split(".")[0];
  return fullTime.substring(0, 16);  // 去掉秒
};
```

---

## 前后端交互流程

### 1. 完整请求流程

#### 1.1 创建服务需求

```
前端操作
↓
用户填写表单
├─ 标题
├─ 描述
├─ 需求时间（日期时间选择器）
├─ 地域
└─ 服务类型
↓
点击"发布"按钮
↓
Vue 方法调用
```

```javascript
// 前端代码
const handleSubmit = async () => {
  const payload = {
    userId: user.id,
    regionId: form.regionId,
    serviceType: form.serviceType,
    title: form.title,
    description: form.description,
    requiredTime: form.requiredTime,  // "2025-12-05 14:00:00"
    imageFiles: form.imageFiles,
    videoFiles: form.videoFiles,
    status: 0
  };
  
  const response = await axios.post('/service-requests', payload);
  
  if (response.data.success) {
    ElMessage.success('发布成功');
    loadRequests();  // 刷新列表
  }
};
```

```
↓
Axios 发送 POST 请求
├─ URL: http://localhost:8080/api/service-requests
├─ Method: POST
├─ Headers: Content-Type: application/json
└─ Body: JSON 格式的 payload
↓
后端接收
```

```java
// 后端代码
@PostMapping
public Result<ServiceRequest> createRequest(
    @RequestBody ServiceRequest request
) {
    // 1. Jackson 自动将 JSON 反序列化为对象
    //    "2025-12-05 14:00:00" → LocalDateTime
    
    // 2. 调用 Service 层
    ServiceRequest created = service.createRequest(request);
    
    // 3. 返回结果
    return Result.success(created);
}
```

```
↓
Service 层处理
├─ 设置默认值
├─ 业务验证
└─ 调用 Mapper
↓
Mapper 层执行 SQL
```

```sql
INSERT INTO service_requests 
(user_id, region_id, service_type, title, description, 
 required_time, image_files, video_files, status)
VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);
```

```
↓
数据库插入记录
├─ 生成自增 ID
└─ 设置 create_time
↓
返回插入的对象
↓
Controller 返回 JSON
```

```json
{
  "success": true,
  "message": "操作成功",
  "data": {
    "id": 123,
    "userId": 2,
    "title": "帮忙买菜",
    "requiredTime": "2025-12-05 14:00:00",
    "createTime": "2025-12-05 10:30:00",
    ...
  }
}
```

```
↓
Axios 接收响应
↓
Vue 更新状态
├─ 显示成功消息
├─ 关闭对话框
└─ 刷新列表
↓
页面自动更新
```

#### 1.2 获取服务列表

```
前端操作
↓
页面加载 / 标签页切换
↓
调用 loadResponses()
```

```javascript
const loadResponses = async () => {
  const user = JSON.parse(localStorage.getItem('user'));
  const response = await axios.get(`/service-responses/user/${user.id}`);
  
  if (response.data.success) {
    responses.value = response.data.data;
  }
};
```

```
↓
Axios 发送 GET 请求
├─ URL: http://localhost:8080/api/service-responses/user/2
└─ Method: GET
↓
后端接收
```

```java
@GetMapping("/user/{userId}")
public Result<List<ServiceResponse>> getResponsesByUserId(
    @PathVariable Integer userId
) {
    List<ServiceResponse> list = service.getResponsesByUserId(userId);
    return Result.success(list);
}
```

```
↓
Service 层调用 Mapper
↓
Mapper 执行 SQL（带 JOIN）
```

```sql
SELECT 
    sr.*,
    u.real_name, u.phone, u.username,
    req.title, req.required_time  -- 关键：获取需求时间
FROM service_responses sr
LEFT JOIN users u ON sr.user_id = u.id
LEFT JOIN service_requests req ON sr.request_id = req.id
WHERE sr.user_id = 2
ORDER BY sr.create_time DESC;
```

```
↓
数据库返回结果集
↓
MyBatis 映射为对象列表
├─ 字段映射（下划线转驼峰）
└─ 类型转换（TIMESTAMP → LocalDateTime）
↓
Controller 返回 JSON
```

```json
{
  "success": true,
  "data": [
    {
      "id": 248,
      "requestId": 2,
      "userId": 2,
      "description": "我可以帮忙采购",
      "status": 0,
      "createTime": "2025-11-30 16:39:55",
      "title": "帮老人买菜",
      "requiredTime": "2025-12-15 14:00:00"  -- 从需求表获取
    },
    ...
  ]
}
```

```
↓
Axios 接收响应
↓
Vue 响应式更新
├─ responses.value = data
└─ computed 属性自动重新计算
↓
表格自动刷新
```

### 2. 数据流向图

```
┌─────────────────────────────────────────────────────────────┐
│                         前端 (Vue 3)                          │
│                                                               │
│  用户操作 → Vue 方法 → Axios 请求                             │
│     ↓                                                         │
│  响应式数据更新 ← Axios 响应 ← 后端返回                       │
└────────────────────────┬────────────────────────────────────┘
                         │
                         │ HTTP/JSON
                         │
┌────────────────────────▼────────────────────────────────────┐
│                      后端 (Spring Boot)                       │
│                                                               │
│  Controller 接收 → Service 处理 → Mapper 查询                │
│     ↓                                                         │
│  Controller 返回 ← Service 返回 ← Mapper 返回                │
└────────────────────────┬────────────────────────────────────┘
                         │
                         │ JDBC/SQL
                         │
┌────────────────────────▼────────────────────────────────────┐
│                    数据库 (H2 Database)                       │
│                                                               │
│  接收 SQL → 执行查询 → 返回结果集                             │
└─────────────────────────────────────────────────────────────┘
```

### 3. 关键交互场景

#### 场景 1：发布新需求

| 步骤 | 前端 | 后端 | 数据库 |
|-----|------|------|--------|
| 1 | 用户填写表单 | - | - |
| 2 | 点击发布按钮 | - | - |
| 3 | 表单验证通过 | - | - |
| 4 | Axios POST 请求 | - | - |
| 5 | - | Controller 接收 | - |
| 6 | - | Jackson 反序列化 | - |
| 7 | - | Service 业务处理 | - |
| 8 | - | Mapper 执行 SQL | - |
| 9 | - | - | INSERT 记录 |
| 10 | - | - | 返回自增 ID |
| 11 | - | Mapper 返回对象 | - |
| 12 | - | Controller 返回 JSON | - |
| 13 | Axios 接收响应 | - | - |
| 14 | 显示成功消息 | - | - |
| 15 | 刷新列表 | - | - |

#### 场景 2：切换标签页刷新数据

| 步骤 | 前端 | 后端 | 数据库 |
|-----|------|------|--------|
| 1 | 用户点击"我的服务"标签 | - | - |
| 2 | activeTab 值变化 | - | - |
| 3 | watch 监听器触发 | - | - |
| 4 | 调用 loadResponses() | - | - |
| 5 | Axios GET 请求 | - | - |
| 6 | - | Controller 接收 | - |
| 7 | - | Service 调用 Mapper | - |
| 8 | - | Mapper 执行 JOIN 查询 | - |
| 9 | - | - | 返回结果集 |
| 10 | - | MyBatis 映射对象 | - |
| 11 | - | Controller 返回 JSON | - |
| 12 | Axios 接收响应 | - | - |
| 13 | responses.value 更新 | - | - |
| 14 | computed 重新计算 | - | - |
| 15 | 表格自动刷新 | - | - |

---

## 启动与部署

### 1. 后端启动

#### 1.1 开发环境启动

```bash
# 进入后端目录
cd backend

# 方式 1：使用 Maven Wrapper（推荐）
./mvnw spring-boot:run

# 方式 2：先编译再运行
./mvnw clean package
java -jar target/backend-0.0.1-SNAPSHOT.jar

# 方式 3：IDE 中运行
# 直接运行 BackendApplication.main() 方法
```

#### 1.2 启动日志解读

```
启动开始
↓
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.5.7)
↓
INFO: Starting BackendApplication
INFO: No active profile set, falling back to 1 default profile: "default"
↓
INFO: Tomcat initialized with port 8080 (http)
INFO: Starting service [Tomcat]
↓
INFO: HikariPool-1 - Starting...
INFO: HikariPool-1 - Start completed.
↓
INFO: H2 console available at '/h2-console'. 
      Database available at 'jdbc:h2:file:./data/testdb'
↓
INFO: Tomcat started on port 8080 (http) with context path '/'
INFO: Started BackendApplication in 1.815 seconds
↓
后端启动完成！
监听地址：http://localhost:8080
```

#### 1.3 验证后端启动

```bash
# 测试 API
curl http://localhost:8080/api/service-requests

# 访问 H2 Console
open http://localhost:8080/h2-console
```

### 2. 前端启动

#### 2.1 开发环境启动

```bash
# 进入前端目录
cd frontend

# 安装依赖（首次）
npm install

# 启动开发服务器
npm run dev
```

#### 2.2 启动日志

```
  VITE v5.x.x  ready in xxx ms

  ➜  Local:   http://localhost:5173/
  ➜  Network: use --host to expose
  ➜  press h + enter to show help
```

#### 2.3 访问应用

```
浏览器访问：http://localhost:5173
```

### 3. 完整启动流程

```bash
# 终端 1：启动后端
cd /Users/chenxuanli/Desktop/web-goodservice/backend
./mvnw spring-boot:run

# 等待后端启动完成（看到 "Started BackendApplication"）

# 终端 2：启动前端
cd /Users/chenxuanli/Desktop/web-goodservice/frontend
npm run dev

# 浏览器访问
open http://localhost:5173
```

### 4. 数据库管理

#### 4.1 访问 H2 Console

```
URL: http://localhost:8080/h2-console

连接信息：
- JDBC URL: jdbc:h2:file:./data/testdb
- 用户名: sa
- 密码: (留空)
```

#### 4.2 常用 SQL 操作

```sql
-- 查看所有表
SHOW TABLES;

-- 查看表结构
SHOW COLUMNS FROM service_requests;

-- 查询数据
SELECT * FROM service_requests ORDER BY create_time DESC LIMIT 10;

-- 更新数据
UPDATE service_requests 
SET required_time = '2025-12-15 14:00:00' 
WHERE id = 1;

-- 删除数据
DELETE FROM service_requests WHERE id = 1;
```

#### 4.3 重置数据库

```bash
# 停止后端服务（Ctrl+C）

# 删除数据库文件
rm -rf backend/data/testdb.mv.db

# 重新启动后端
cd backend
./mvnw spring-boot:run

# 数据库会重新初始化，执行 schema.sql 和 data.sql
```

### 5. 故障排查

#### 问题 1：端口被占用

```bash
# 查看端口占用
lsof -i :8080

# 杀死进程
kill -9 <PID>
```

#### 问题 2：数据库连接失败

```bash
# 检查数据库文件
ls -lh backend/data/

# 检查配置
cat backend/src/main/resources/application.properties
```

#### 问题 3：前端无法连接后端

```bash
# 检查后端是否启动
curl http://localhost:8080/api/service-requests

# 检查 CORS 配置
# 确保 CorsConfig.java 中允许 http://localhost:5173
```

---

## 总结

### 核心设计思想

1. **分层架构**：Controller → Service → Mapper → Database
2. **前后端分离**：RESTful API 通信
3. **响应式设计**：Vue 3 响应式数据流
4. **数据关联**：通过 JOIN 查询减少请求次数
5. **智能补充**：前端补充后端缺失的关联数据

### 关键技术点

1. **后端**：
   - Spring Boot 自动配置
   - MyBatis 注解式 SQL
   - HikariCP 连接池
   - Jackson 日期时间处理
   - 事务管理

2. **前端**：
   - Vue 3 Composition API
   - Axios 拦截器
   - Element Plus 组件
   - 响应式计算属性
   - watch 监听器

3. **数据库**：
   - H2 嵌入式数据库
   - 自动初始化脚本
   - 外键关联
   - 时间戳自动更新

### 数据流转

```
用户操作 → Vue 组件 → Axios → Controller → Service → Mapper → Database
                                                                    ↓
用户界面 ← Vue 更新 ← Axios ← Controller ← Service ← Mapper ← 查询结果
```

这个系统设计文档涵盖了从后端启动到前后端交互的完整流程，希望能帮助你理解整个系统的架构和运行机制！
