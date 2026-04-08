# 快速启动指南

## ⚠️ Maven配置说明

**检测到Maven已安装在**: `C:\software\apache-maven-3.6.2`

### 选项1：使用启动脚本（推荐）✨

脚本已自动配置Maven路径，**无需设置环境变量**，直接运行即可：

```
双击: backend\start.bat
```

### 选项2：配置全局环境变量（一劳永逸）

如果希望在任何地方都能使用 `mvn` 命令：

```
右键以管理员身份运行: setup-maven-env.bat
```

然后**重启所有命令行窗口**即可。

---

## 方法一：使用自动化启动脚本（推荐）✨

### Windows用户

1. **一键启动全部服务**（后端+前端）
   ```
   双击运行: start-all.bat
   ```

2. **单独启动后端**
   ```
   双击运行: backend/start.bat
   ```

3. **单独启动前端**
   ```
   双击运行: start-frontend.bat
   ```

### 脚本功能
- ✅ 自动检测Java环境
- ✅ 自动检测Node.js环境
- ✅ 自动检测MySQL服务
- ✅ 自动下载和使用Maven Wrapper（无需安装Maven）
- ✅ 自动安装前端依赖（使用淘宝镜像加速）
- ✅ 友好的中文提示信息

---

## 方法二：手动安装Maven

### 1. 下载Maven
访问：https://maven.apache.org/download.cgi

下载：`apache-maven-3.9.x-bin.zip`

### 2. 解压到目录
例如：`C:\Program Files\Apache\maven`

### 3. 配置环境变量

#### 添加系统变量
```
变量名: MAVEN_HOME
变量值: C:\Program Files\Apache\maven
```

#### 修改Path变量
添加：`%MAVEN_HOME%\bin`

### 4. 验证安装
打开新的PowerShell窗口：
```powershell
mvn -version
```

应该看到类似输出：
```
Apache Maven 3.9.x
Java version: 1.8.x
```

### 5. 启动项目
```powershell
# 后端
cd backend
mvn spring-boot:run

# 前端（新窗口）
cd frontend
npm run serve
```

---

## 方法三：使用IDE（最简单）🎯

### IntelliJ IDEA

1. **打开项目**
   - File → Open → 选择 `backend` 文件夹

2. **等待Maven导入**
   - IDEA会自动下载Maven并导入依赖

3. **运行后端**
   - 找到 `BookmarkManagerApplication.java`
   - 右键 → Run 'BookmarkManagerApplication'

4. **运行前端**
   - 打开Terminal
   - `cd ../frontend`
   - `npm run serve`

### VS Code

1. **安装扩展**
   - Extension Pack for Java
   - Spring Boot Extension Pack

2. **打开项目**
   - File → Open Folder → 选择整个项目

3. **运行后端**
   - 找到 `BookmarkManagerApplication.java`
   - 点击上方的 "Run" 按钮

4. **运行前端**
   - Terminal → New Terminal
   - `cd frontend && npm run serve`

---

## 前置要求检查清单

### 必需软件
- [x] JDK 1.8 或更高版本
- [ ] Maven 3.6+ **（或使用start.bat脚本）**
- [x] Node.js 14+ 和 npm
- [x] MySQL 8.0

### 数据库准备
```sql
-- 1. 确保MySQL服务已启动
-- 2. 执行初始化脚本
mysql -u root -p < database.sql

-- 3. 确认数据库密码与配置一致
-- 文件: backend/src/main/resources/application.properties
spring.datasource.password=root  ← 修改为你的密码
```

---

## 常见问题

### Q1: 提示"Java不是内部或外部命令"
**解决**: 安装JDK并配置环境变量
- 下载: https://www.oracle.com/java/technologies/javase/javase8-archive-downloads.html
- 配置JAVA_HOME环境变量

### Q2: 提示"node不是内部或外部命令"
**解决**: 安装Node.js
- 下载: https://nodejs.org/zh-cn/
- 选择LTS版本

### Q3: 前端npm install很慢
**解决**: 使用淘宝镜像
```bash
npm config set registry https://registry.npmmirror.com
npm install
```

### Q4: 数据库连接失败
**解决**: 
1. 检查MySQL服务是否启动
2. 修改 `backend/src/main/resources/application.properties` 中的密码
3. 确认已执行 `database.sql`

### Q5: 端口被占用
**解决**: 
- 后端8080被占用: 修改 `application.properties` 的 `server.port`
- 前端8081被占用: 修改 `frontend/vue.config.js` 的 `devServer.port`

---

## 推荐启动流程

### 首次启动
```
1. 执行 database.sql 初始化数据库
2. 修改 application.properties 中的数据库密码
3. 双击 start-all.bat 一键启动
4. 浏览器访问 http://localhost:8081
5. 使用 admin / admin123 登录
```

### 日常启动
```
直接双击 start-all.bat 即可
```

---

## 技术栈

### 后端
- Spring Boot 2.7.18
- Java 8
- MyBatis Plus 3.5.3
- MySQL 8.0
- JWT认证

### 前端
- Vue 2.6
- Element UI
- Axios
- Vue Router
- Vuex

---

## 默认账号

**超级管理员**: 
- 用户名: `admin`
- 密码: `admin123`

**注意**: 首次登录后请立即修改密码！

---

## 获取帮助

如遇到问题：
1. 查看控制台错误信息
2. 检查日志文件
3. 确认所有前置要求已满足
4. 参考本文档的常见问题部分
