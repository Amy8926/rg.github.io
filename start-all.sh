#!/usr/bin/env bash
# 启动四个微服务（需要先 mvn clean package -DskipTests）
cd "$(dirname "$0")"

start_one() {
  local name=$1
  local jar=$2
  nohup java -jar "$jar" > "logs-$name.log" 2>&1 &
  echo "[$name] pid=$! 日志：logs-$name.log"
  sleep 6
}

start_one ai campus-ai-service/target/campus-ai-service-1.0.0.jar
start_one user campus-user-service/target/campus-user-service-1.0.0.jar
start_one order campus-workorder-service/target/campus-workorder-service-1.0.0.jar
start_one stat campus-stat-service/target/campus-stat-service-1.0.0.jar

echo ""
echo "全部启动完成："
echo "  AI      http://localhost:8183/ai/health"
echo "  用户    http://localhost:8181/user/list"
echo "  工单    http://localhost:8182/workorder/all"
echo "  统计    http://localhost:8184/stat/dashboard"
