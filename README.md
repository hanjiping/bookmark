# 书签管理系统

一个完整的网页标签收藏管理系统，支持Chrome书签导入导出，多文件夹管理。

## 技术栈

### 后端
- Spring Boot 2.7.18
- Java 8
- MySQL 8.0
- MyBatis Plus 3.5.3
- Maven

### 前端
- Vue 2.6
- Element UI
- Axios
- Vue Router
- Vuex

## 功能特性

✅ 用户注册登录  
✅ JWT Token认证  
✅ 多用户数据隔离  
✅ 超级管理员权限  
✅ 书签的增删改查  
✅ 多级文件夹管理  
✅ 书签搜索功能  
✅ Chrome书签格式导入  
✅ Chrome书签格式导出  
✅ 访问次数统计  
✅ 响应式界面设计  

## 数据库配置

数据库连接信息：
- 地址：127.0.0.1:3306
- 数据库名：bxsc
- 用户名：root
- 密码：123456（请在application.properties中修改）

默认账号：
- 超级管理员：admin / admin123

## 快速开始

### 1. 数据库初始化

```bash
# 在MySQL中执行database.sql脚本
mysql -u root -p < database.sql
```

### 2. 启动后端

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端服务将运行在：http://localhost:8080/api

### 3. 启动前端

```bash
cd frontend
npm install
npm run serve
```

前端服务将运行在：http://localhost:8081

## API接口

### 书签管理
- `GET /api/bookmarks` - 获取所有书签
- `GET /api/bookmarks/folder/{folderId}` - 获取指定文件夹的书签
- `GET /api/bookmarks/{id}` - 获取单个书签
- `POST /api/bookmarks` - 创建书签
- `PUT /api/bookmarks/{id}` - 更新书签
- `DELETE /api/bookmarks/{id}` - 删除书签
- `GET /api/bookmarks/search?keyword=xxx` - 搜索书签
- `POST /api/bookmarks/{id}/visit` - 记录访问

### 文件夹管理
- `GET /api/folders` - 获取所有文件夹
- `GET /api/folders/root` - 获取根文件夹
- `GET /api/folders/parent/{parentId}` - 获取子文件夹
- `GET /api/folders/{id}` - 获取单个文件夹
- `POST /api/folders` - 创建文件夹
- `PUT /api/folders/{id}` - 更新文件夹
- `DELETE /api/folders/{id}` - 删除文件夹

### Chrome书签导入导出
- `GET /api/bookmarks/export/chrome` - 导出为Chrome格式
- `POST /api/bookmarks/import/chrome` - 从Chrome格式导入

### 用户认证
- `POST /api/auth/register` - 用户注册
- `POST /api/auth/login` - 用户登录

### 管理员接口（需要ADMIN权限）
- `GET /api/auth/users` - 获取所有用户
- `PUT /api/auth/users/{id}/status` - 禁用/启用用户
- `DELETE /api/auth/users/{id}` - 删除用户

## Chrome书签格式说明

导出的JSON文件兼容Google Chrome浏览器书签格式，可以直接在Chrome中导入：

1. 打开Chrome浏览器
2. 访问 chrome://bookmarks/
3. 点击右上角三个点
4. 选择"导入书签"
5. 选择导出的JSON文件

同样，也可以从Chrome导出书签后导入到本系统。

## 项目结构

```
demo/
├── database.sql                    # 数据库脚本
├── backend/                        # 后端项目
│   ├── pom.xml
│   └── src/main/java/com/bookmark/manager/
│       ├── BookmarkManagerApplication.java
│       ├── config/                 # 配置类
│       ├── controller/             # 控制器
│       ├── dto/                    # 数据传输对象
│       ├── entity/                 # 实体类
│       ├── repository/             # 数据访问层
│       └── service/                # 业务逻辑层
└── frontend/                       # 前端项目
    ├── package.json
    ├── vue.config.js
    └── src/
        ├── main.js
        ├── App.vue
        ├── api/                    # API接口
        ├── router/                 # 路由配置
        ├── store/                  # 状态管理
        └── views/                  # 页面组件
```

## 注意事项

1. 首次运行前请先执行database.sql初始化数据库
2. 确保MySQL服务已启动
3. 修改backend/src/main/resources/application.properties中的数据库密码
4. 前后端需要同时运行才能正常使用
5. 默认超级管理员账号：admin / admin123
6. 所有API请求（除登录注册外）都需要在Header中携带Token：Authorization: Bearer {token}
7. 每个用户的数据完全隔离，互不影响

## 开发环境

- JDK 1.8+
- Node.js 14+
- MySQL 8.0+
- Maven 3.6+
