yj@echo off
chcp 65001 >nul
echo ========================================
echo   书签管理系统 - 后端启动
echo ========================================
echo.

REM 检查Java是否安装
java -version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到Java环境，请先安装JDK 1.8或更高版本
    pause
    exit /b 1
)

echo [√] Java环境检测通过
echo.

REM 检查Maven是否安装
mvn -version >nul 2>&1
if errorlevel 1 (
    echo [错误] 未检测到Maven，请确认已正确配置环境变量
    pause
    exit /b 1
)

echo [√] Maven环境检测通过
echo.
echo ========================================
echo   正在启动Spring Boot应用...
echo ========================================
echo.
echo [提示] 后端服务将运行在: http://localhost:8080/api
echo [提示] 按 Ctrl+C 可停止服务
echo.

mvn clean spring-boot:run

pause
