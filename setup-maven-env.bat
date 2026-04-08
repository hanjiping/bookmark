@echo off
chcp 65001 >nul
echo ========================================
echo   配置Maven环境变量（管理员权限）
echo ========================================
echo.
echo [提示] 此脚本需要管理员权限来设置系统环境变量
echo [提示] 请在弹出的UAC窗口中点击"是"
echo.
pause

REM 以管理员权限运行
net session >nul 2>&1
if %errorLevel% neq 0 (
    echo [错误] 需要管理员权限，正在请求提升...
    powershell -Command "Start-Process '%~f0' -Verb RunAs"
    exit /b
)

echo.
echo [1/3] 设置 MAVEN_HOME 环境变量...
setx MAVEN_HOME "C:\software\apache-maven-3.6.2" /M
if errorlevel 1 (
    echo [错误] 设置 MAVEN_HOME 失败
) else (
    echo [√] MAVEN_HOME 设置成功
)

echo.
echo [2/3] 添加 Maven 到 Path...
for /f "skip=2 tokens=2,*" %%A in ('reg query "HKLM\System\CurrentControlSet\Control\Session Manager\Environment" /v Path 2^>nul') do (
    set "OLD_PATH=%%B"
)

echo "%OLD_PATH%" | findstr /C:"%MAVEN_HOME%\bin" >nul
if errorlevel 1 (
    setx Path "%OLD_PATH%;%MAVEN_HOME%\bin" /M
    echo [√] Path 更新成功
) else (
    echo [!] Maven 已在 Path 中
)

echo.
echo [3/3] 验证配置...
echo.

REM 刷新环境变量
set PATH=%MAVEN_HOME%\bin;%PATH%

echo Maven版本:
mvn -version

echo.
echo ========================================
echo   配置完成！
echo ========================================
echo.
echo [提示] 请关闭当前所有命令行窗口
echo [提示] 重新打开后即可直接使用 mvn 命令
echo.
pause
