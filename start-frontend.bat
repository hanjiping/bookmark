@echo off
chcp 65001 >nul
echo ========================================
echo   书签管理系统 - 前端启动脚本
echo ========================================
echo.

REM 检查Node.js是否安装
node --version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到Node.js，请先安装Node.js 14或更高版本
    echo 下载地址: https://nodejs.org/zh-cn/
    pause
    exit /b 1
)

echo [√] Node.js环境检测通过
for /f "tokens=*" %%i in ('node --version') do set NODE_VERSION=%%i
echo [信息] Node.js版本: %NODE_VERSION%
echo.

REM 检查npm是否安装
npm --version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到npm，请重新安装Node.js
    pause
    exit /b 1
)

echo [√] npm环境检测通过
for /f "tokens=*" %%i in ('npm --version') do set NPM_VERSION=%%i
echo [信息] npm版本: %NPM_VERSION%
echo.

cd frontend

REM 检查node_modules是否存在
if not exist "node_modules" (
    echo [!] 首次运行，正在安装依赖...
    echo [提示] 这可能需要几分钟时间，请耐心等待...
    echo.
    
    REM 使用淘宝镜像加速
    echo [提示] 使用淘宝镜像源加速下载...
    call npm config set registry https://registry.npmmirror.com
    
    call npm install
    if errorlevel 1 (
        echo.
        echo [错误] 依赖安装失败，请检查网络连接后重试
        pause
        exit /b 1
    )
    
    echo.
    echo [√] 依赖安装成功
    echo.
)

echo ========================================
echo   正在启动前端开发服务器...
echo ========================================
echo.
echo [提示] 前端服务将运行在: http://localhost:8081
echo [提示] 按 Ctrl+C 可停止服务
echo.

call npm run serve

pause
