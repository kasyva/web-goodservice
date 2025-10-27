# 好服务平台 - 运行说明

## ✅ 后端已成功启动！

后端服务正在 http://localhost:8080 运行

## 快速启动前端

在**新的终端窗口**中执行：

```bash
cd /Users/chenxuanli/Desktop/web-goodservice/frontend
npm install
npm run serve
```



## 访问系统

**注意：后端当前已停止。如需启动，请查看下文"重新启动后端"部分。**

- **前端地址**: http://localhost:8084
- **后端地址**: http://localhost:8080
- **H2数据库控制台**: http://localhost:8080/h2-console

## 默认账户

### 管理员
- 用户名: `admin`
- 密码: `admin`

### 测试用户
- 用户名: `user001`
- 密码: `user001`

## 重新启动后端

如果后端停止，执行：

```bash
cd /Users/chenxuanli/Desktop/web-goodservice/backend
./mvnw spring-boot:run
```

## H2数据库访问

如果需要直接访问数据库：

1. 访问 http://localhost:8080/h2-console
2. JDBC URL: `jdbc:h2:file:./data/testdb` (或使用绝对路径)
3. 用户名: `sa`
4. 密码: (留空)

