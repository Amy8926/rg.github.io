@echo off
chcp 65001 >nul
echo === 启动校园智能工单运维平台后端（顺序：AI -> 用户 -> 工单 -> 统计）===
cd /d %~dp0

start "AI服务 8183" cmd /k java -jar campus-ai-service\target\campus-ai-service-1.0.0.jar
timeout /t 8 /nobreak >nul

start "用户服务 8181" cmd /k java -jar campus-user-service\target\campus-user-service-1.0.0.jar
timeout /t 8 /nobreak >nul

start "工单服务 8182" cmd /k java -jar campus-workorder-service\target\campus-workorder-service-1.0.0.jar
timeout /t 8 /nobreak >nul

start "统计服务 8184" cmd /k java -jar campus-stat-service\target\campus-stat-service-1.0.0.jar

echo 四个服务已启动，浏览器打开：http://localhost:8182/workorder/all 验证
pause
