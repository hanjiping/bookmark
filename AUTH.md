# 用户认证与权限管理

## 概述

系统已集成完整的用户认证和权限管理功能，支持多用户数据隔离和超级管理员权限控制。

## 核心特性

### 1. 用户注册登录
- ✅ 用户名密码注册
- ✅ BCrypt加密存储密码
- ✅ JWT Token认证
- ✅ Token有效期24小时

### 2. 多用户数据隔离
- ✅ 每个用户的书签和文件夹完全独立
- ✅ 基于userId的数据查询过滤
- ✅ 用户无法访问其他用户的数据

### 3. 超级管理员权限
- ✅ 默认管理员账号：admin / admin123
- ✅ 管理员可以查看所有用户
- ✅ 管理员可以禁用/启用用户
- ✅ 管理员可以删除用户及其所有数据

## 数据库设计

### 用户表 (sys_user)
```sql
- id: 用户ID
- username: 用户名（唯一）
- password: 加密后的密码
- email: 邮箱
- phone: 手机号
- nickname: 昵称
- avatar: 头像URL
- role: 角色（ADMIN/USER）
- status: 状态（0-禁用，1-启用）
- last_login_time: 最后登录时间
```

### 数据关联
- bookmark_folder.user_id -> sys_user.id
- bookmark.user_id -> sys_user.id
- 级联删除：删除用户时自动删除其所有书签和文件夹

## API接口

### 公开接口（无需Token）
```
POST /api/auth/register   # 用户注册
POST /api/auth/login      # 用户登录
```

### 需要认证的接口（需要Token）
所有其他API都需要在请求头中携带Token：
```
Authorization: Bearer {token}
```

### 管理员专用接口（需要ADMIN角色）
```
GET    /api/auth/users           # 获取所有用户
PUT    /api/auth/users/{id}/status  # 禁用/启用用户
DELETE /api/auth/users/{id}      # 删除用户
```

## 前端实现

### 路由守卫
- 未登录用户访问受保护页面会自动跳转到登录页
- 已登录用户访问登录页会自动跳转到主页

### Token管理
- 登录后Token存储在localStorage
- 每次API请求自动携带Token
- Token失效时自动跳转到登录页

### 用户信息显示
- 顶部显示当前用户昵称/用户名
- 超级管理员显示特殊标识
- 提供退出登录功能

## 后端实现

### JWT认证流程
1. 用户登录成功后生成JWT Token
2. Token包含：userId, username, role
3. 拦截器验证Token有效性
4. 从Token中提取用户信息存入request

### 数据隔离实现
```java
// Controller层从request获取userId
Long userId = (Long) request.getAttribute("userId");

// Service层使用userId过滤数据
bookmarkRepository.findByUserIdOrderByCreatedTimeDesc(userId);
```

### 权限控制
```java
// 检查管理员权限
private void checkAdmin(HttpServletRequest request) {
    String role = (String) request.getAttribute("role");
    if (!"ADMIN".equals(role)) {
        throw new RuntimeException("需要管理员权限");
    }
}
```

## 使用示例

### 1. 用户注册
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "123456",
    "email": "test@example.com",
    "nickname": "测试用户"
  }'
```

### 2. 用户登录
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "123456"
  }'

# 响应示例
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "username": "testuser",
  "nickname": "测试用户",
  "role": "USER",
  "userId": 2
}
```

### 3. 使用Token访问API
```bash
curl http://localhost:8080/api/bookmarks \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

### 4. 管理员操作用户
```bash
# 获取所有用户
curl http://localhost:8080/api/auth/users \
  -H "Authorization: Bearer {admin_token}"

# 禁用用户
curl -X PUT http://localhost:8080/api/auth/users/2/status?status=0 \
  -H "Authorization: Bearer {admin_token}"

# 删除用户
curl -X DELETE http://localhost:8080/api/auth/users/2 \
  -H "Authorization: Bearer {admin_token}"
```

## 安全建议

1. **修改默认管理员密码**
   - 首次登录后立即修改admin账号密码

2. **JWT密钥配置**
   - 在生产环境中修改application.properties中的jwt.secret

3. **HTTPS**
   - 生产环境建议使用HTTPS传输

4. **Token刷新**
   - 当前Token有效期24小时
   - 可根据需要实现Token刷新机制

5. **密码策略**
   - 建议实施更强的密码复杂度要求
   - 添加密码重置功能

## 常见问题

### Q: 如何重置用户密码？
A: 目前需要管理员直接操作数据库，后续可添加密码重置功能。

### Q: Token过期怎么办？
A: 前端会自动检测到401错误并跳转到登录页，重新登录即可。

### Q: 如何实现记住我功能？
A: 可以延长Token有效期或实现Refresh Token机制。

### Q: 管理员可以看到其他用户的书签吗？
A: 不可以。系统设计为完全数据隔离，管理员只能管理用户账号，不能访问用户数据。
