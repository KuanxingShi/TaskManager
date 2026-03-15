@echo off
REM [AI] 2026-02-22 kxshi: REST API 快速测试脚本 (Windows)

setlocal enabledelayedexpansion

set BASE_URL=http://localhost:5001
for /f "tokens=1-3 delims=/ " %%a in ('date /t') do (set TODAY=%%c-%%a-%%b)

echo =========================================
echo TaskManager Spring Boot API 测试
echo =========================================
echo.

REM 测试1: 获取今天的日任务
echo 1. 获取今天的日任务 (GET /api/daily)
curl -s "%BASE_URL%/api/daily?date=%TODAY%"
echo.
echo.

REM 测试2: 添加日任务
echo 2. 添加日任务 (POST /api/daily)
curl -s -X POST "%BASE_URL%/api/daily" ^
  -H "Content-Type: application/json" ^
  -d "{\"date\": \"%TODAY%\", \"title\": \"测试任务\", \"priority\": \"紧急重要\"}"
echo.
echo.

REM 测试3: 获取周任务
echo 3. 获取本周的周任务 (GET /api/weekly)
curl -s "%BASE_URL%/api/weekly"
echo.
echo.

echo =========================================
echo 测试完成！
echo 访问 H2 控制台: %BASE_URL%/h2-console
echo =========================================

pause
