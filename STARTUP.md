# 快速启动指南

## 前置要求

1. JDK 1.8 已安装并配置环境变量
2. Maven 3.6+ 已安装
3. Node.js 14+ 和 npm 已安装
4. MySQL 8.0 已安装并运行

## 第一步：初始化数据库

1. 确保MySQL服务正在运行
2. 修改 `backend/src/main/resources/application.properties` 中的数据库密码
3. 执行数据库脚本：

```bash
mysql -u root -p < database.sql
```

或者在MySQL客户端中手动执行 `database.sql` 文件的内容。

## 第二步：启动后端服务

打开终端，进入backend目录：

```bash
cd backend
```

编译并运行：

```bash
mvn clean package
mvn spring-boot:run
```

或者直接运行：

```bash
mvn spring-boot:run
```

后端服务将在 http://localhost:8080/api 启动

## 第三步：启动前端服务

打开新的终端，进入frontend目录：

```bash
cd frontend
```

安装依赖（首次运行需要）：

```bash
npm install
```

启动开发服务器：

```bash
npm run serve
```

前端服务将在 http://localhost:8081 启动

## 第四步：访问应用

在浏览器中打开：http://localhost:8081

## 常见问题

### 1. 数据库连接失败
- 检查MySQL服务是否启动
- 确认application.properties中的用户名和密码是否正确
- 确认数据库bxsc1已创建

### 2. 端口被占用
- 后端端口8080被占用：修改application.properties中的server.port
- 前端端口8081被占用：修改vue.config.js中的devServer.port

### 3. npm install失败
- 尝试使用淘宝镜像：`npm config set registry https://registry.npmmirror.com`
- 删除node_modules文件夹后重新install

### 4. Maven下载依赖慢
- 配置阿里云Maven镜像：在backend/pom.xml中添加mirror配置

## 测试Chrome书签导入导出

### 导出测试
1. 在应用中添加一些书签和文件夹
2. 点击"导出Chrome书签"按钮
3. 会下载一个JSON文件

### 导入测试
1. 从Chrome浏览器导出书签（chrome://bookmarks/ -> 导出书签）
2. 在应用中点击"导入Chrome书签"按钮
3. 选择导出的JSON文件
4. 导入成功后刷新页面查看

## API测试

可以使用Postman或curl测试API：

```bash
# 获取所有书签
curl http://localhost:8080/api/bookmarks

# 获取所有文件夹
curl http://localhost:8080/api/folders

# 创建书签
curl -X POST http://localhost:8080/api/bookmarks \
  -H "Content-Type: application/json" \
  -d '{"title":"测试","url":"https://www.example.com","folderId":1}'
```

## 停止服务

- 后端：在终端按 Ctrl+C
- 前端：在终端按 Ctrl+C
