#!/bin/bash

# 漏洞星球后端启动脚本
# Usage: ./start.sh [profile]

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR/backend"

PROFILE="${1:-dev}"
HOST="${HOST:-0.0.0.0}"
PORT="${PORT:-8080}"

echo "======================================"
echo "  漏洞星球 (VulnPlanet) 启动脚本"
echo "======================================"
echo ""

# 检查是否已有进程在运行
EXISTING_PID=$(lsof -ti:$PORT 2>/dev/null || echo "")
if [ -n "$EXISTING_PID" ]; then
    echo "⚠️  端口 $PORT 已被占用 (PID: $EXISTING_PID)"
    read -p "是否终止该进程？(y/n): " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        kill -9 $EXISTING_PID 2>/dev/null
        echo "✅ 已终止旧进程"
        sleep 2
    else
        echo "❌ 启动取消"
        exit 1
    fi
fi

# 检查 Maven
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven 未安装，请先安装 Maven"
    exit 1
fi

# 编译项目
echo "📦 正在编译项目..."
mvn clean package -DskipTests -q

# 启动应用
echo ""
echo "🚀 启动应用 (监听：$HOST:$PORT, 环境：$PROFILE)..."
echo "   日志文件：/tmp/vulnplanet.log"
echo ""

nohup java -jar \
    target/vuln-plat-backend-0.0.1-SNAPSHOT.jar \
    --spring.profiles.active=$PROFILE \
    --server.port=$PORT \
    --server.address=$HOST \
    > /tmp/vulnplanet.log 2>&1 &

PID=$!
echo "✅ 应用已启动 (PID: $PID)"

# 等待启动完成
echo ""
echo "⏳ 等待应用启动..."
for i in {1..30}; do
    if curl -s "http://localhost:$PORT/api/v1/home/stats" > /dev/null 2>&1; then
        echo ""
        echo "======================================"
        echo "  ✅ 应用启动成功！"
        echo "======================================"
        echo ""
        if [ "$HOST" = "0.0.0.0" ]; then
            echo "  📍 访问地址：http://<IP>:$PORT 或 http://localhost:$PORT"
        else
            echo "  📍 访问地址：http://$HOST:$PORT"
        fi
        echo "  📊 健康检查：http://localhost:$PORT/api/v1/home/stats"
        echo "  📝 日志文件：/tmp/vulnplanet.log"
        echo ""
        echo "  停止命令：./stop.sh"
        echo ""
        exit 0
    fi
    sleep 1
done

echo ""
echo "❌ 启动超时，请检查日志：/tmp/vulnplanet.log"
exit 1
