#!/usr/bin/env bash
# deploy.sh  —— 一键：编译 → 打包 → 部署
# Usage: ./deploy.sh [port] [profile] [jar_path]

set -e

############## 可配置变量 ##############
HOST="root@your-server"
APP_NAME="jade-market"
JAR_DEFAULT="./target/${APP_NAME}-1.0.0.jar"
MVN_CMD="${MVN_CMD:-mvn}"          # 若本机用 Maven Wrapper，可 MVN_CMD=./mvnw
########################################

PORT=${1:-443}
PROFILE=${2:-prod}
JAR=${3:-$JAR_DEFAULT}

############## 1) Maven 编译打包 ##############
echo "🛠️  Maven 清理并打包 ..."
$MVN_CMD clean package -DskipTests

############## 2) 检查 jar 是否已生成 ##############
if [ ! -f "$JAR" ]; then
  echo "❌ 打包失败，找不到 $JAR"
  exit 1
fi

############## 3) 其余逻辑保持不变 ##############
TIME=$(date +%Y%m%d%-H%M%S)
REMOTE_BASE=$(ssh "$HOST" 'echo $HOME')/app
REMOTE_DIR="$REMOTE_BASE/$TIME"

echo "📦 创建远程目录 $REMOTE_DIR ..."
ssh "$HOST" "mkdir -p $REMOTE_DIR"

echo "⬆️  上传 jar ..."
rsync -azP "$JAR" "$HOST:$REMOTE_DIR/${APP_NAME}.jar"

echo "🔍 检查端口 $PORT ..."
PID=$(ssh "$HOST" "lsof -t -i:$PORT 2>/dev/null || true")
if [ -n "$PID" ]; then
  ssh "$HOST" "kill -15 $PID"
  for i in {1..10}; do
    ssh "$HOST" "kill -0 $PID" 2>/dev/null || break
    sleep 1
  done
fi

echo "🚀 启动应用 ..."
CMD="cd $REMOTE_DIR && \
     nohup java -jar ${APP_NAME}.jar \
       --server.port=$PORT \
       --spring.profiles.active=$PROFILE \
       >nohup.out 2>&1 & \
     echo \$! > app.pid"
ssh "$HOST" "$CMD"

# nohup java -jar jade-market.jar --server.port=8080 --spring.profiles.active=prod  > nohup.out 2>&1 &

echo "✅ 部署完成，日志：$HOST:$REMOTE_DIR/nohup.out"