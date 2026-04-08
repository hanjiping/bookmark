@echo off
chcp 65001 >nul
echo ========================================
echo   书签管理系统 - 一键启动
echo ========================================
echo.

echo [提示] 此脚本将同时启动后端和前端服务
echo [提示] 请确保MySQL数据库已启动并执行了database.sql
echo.

REM 检查MySQL是否运行
echo [检查] 正在检测MySQL服务状态...
sc query MySQL80 >nul 2>&1
if errorlevel 1 (
    sc query MySQL >nul 2>&1
    if errorlevel 1 (
        echo [警告] 未检测到MySQL服务，请确保MySQL已启动
        echo [警告] 按任意键继续，或按Ctrl+C退出...
        pause >nul
    ) else (
        echo [√] MySQL服务正在运行
    )
) else (
    echo [√] MySQL服务正在运行
)

echo.
echo ========================================
echo   步骤 1/2: 启动后端服务
echo ========================================
echo.

start "书签管理系统-后端" cmd /k "cd backend && start.bat"

echo [提示] 后端服务正在启动，请稍候...
timeout /t 10 /nobreak >nul

echo.
echo ========================================
echo   步骤 2/2: 启动前端服务  
echo ========================================
echo.

start "书签管理系统-前端" cmd /k "start-frontend.bat"

echo.
echo ========================================
echo   启动完成！
echo ========================================
echo.
echo [信息] 后端服务: http://localhost:8080/api
echo [信息] 前端服务: http://localhost:8081
echo.
echo [提示] 两个命令行窗口已打开
echo [提示] 请在浏览器中访问: http://localhost:8081
echo.
echo [默认账号] admin / admin123
echo.
echo [提示] 关闭窗口即可停止服务
echo ========================================
echo.
pause
