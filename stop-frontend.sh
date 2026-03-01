#!/bin/bash

# 漏洞星球前端停止脚本
# Usage: ./stop-frontend.sh

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR/frontend"

PORT="${PORT:-3000}"

echo "======================================"
echo "  停止漏洞星球前端"
echo "======================================"
echo ""

# 查找并终止进程
FRONTEND_PID=$(lsof -ti:$PORT 2>/dev/null || echo "")

if [ -n "$FRONTEND_PID" ]; then
    echo "📍 找到前端进程 (PID: $FRONTEND_PID, 端口：$PORT)"
    kill $FRONTEND_PID 2>/dev/null || true
    sleep 2
    
    # 检查是否已停止
    if kill -0 $FRONTEND_PID 2>/dev/null; then
        echo "⚠️  进程仍在运行，强制终止..."
        kill -9 $FRONTEND_PID 2>/dev/null || true
    fi
    
    echo "✅ 前端已停止"
else
    echo "ℹ️  未找到运行中的前端进程"
fi

echo ""
