#!/bin/bash

# 漏洞星球前端启动脚本
# Usage: ./start-frontend.sh

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR/frontend"

HOST="${HOST:-0.0.0.0}"
PORT="${PORT:-3000}"
BACKEND_URL="${BACKEND_URL:-http://localhost:8080}"

echo "======================================"
echo "  漏洞星球前端 (VulnPlanet Frontend)"
echo "======================================"
echo ""

# 检查 Node.js
if ! command -v node &> /dev/null; then
    echo "❌ Node.js 未安装，请先安装 Node.js"
    exit 1
fi

# 检查依赖
if [ ! -d "node_modules" ]; then
    echo "📦 正在安装依赖..."
    npm install
fi

# 启动开发服务器
echo ""
echo "🚀 启动开发服务器 (监听：$HOST:$PORT)..."
echo "   后端 API: $BACKEND_URL"
echo ""

# 设置代理环境变量
export VITE_API_PROXY_TARGET=$BACKEND_URL

# 使用 nohup 后台运行
nohup npm run dev -- --port $PORT --host $HOST > /tmp/vulnplanet-frontend.log 2>&1 &

PID=$!
echo "✅ 前端已启动 (PID: $PID)"

# 等待启动完成
echo ""
echo "⏳ 等待前端启动..."
for i in {1..15}; do
    if curl -s "http://localhost:$PORT" > /dev/null 2>&1; then
        echo ""
        echo "======================================"
        echo "  ✅ 前端启动成功！"
        echo "======================================"
        echo ""
        if [ "$HOST" = "0.0.0.0" ]; then
            echo "  📍 访问地址：http://<IP>:$PORT 或 http://localhost:$PORT"
        else
            echo "  📍 访问地址：http://$HOST:$PORT"
        fi
        echo "  📝 日志文件：/tmp/vulnplanet-frontend.log"
        echo ""
        echo "  停止命令：./stop-frontend.sh"
        echo ""
        exit 0
    fi
    sleep 1
done

echo ""
echo "⚠️  启动超时，请检查日志：/tmp/vulnplanet-frontend.log"
exit 1
