#!/bin/bash

# 漏洞星球后端停止脚本
# Usage: ./stop.sh

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

PORT="${PORT:-8080}"

echo "======================================"
echo "  漏洞星球 (VulnPlanet) 停止脚本"
echo "======================================"
echo ""

# 查找进程
PID=$(lsof -ti:$PORT 2>/dev/null || echo "")

if [ -z "$PID" ]; then
    echo "✅ 应用未运行 (端口：$PORT)"
    exit 0
fi

echo "📍 找到进程 (PID: $PID, 端口：$PORT)"

# 停止进程
kill $PID 2>/dev/null || true

# 等待进程结束
for i in {1..10}; do
    if ! kill -0 $PID 2>/dev/null; then
        echo "✅ 应用已停止"
        exit 0
    fi
    sleep 1
done

# 强制停止
kill -9 $PID 2>/dev/null || true
echo "✅ 应用已强制停止"

exit 0
