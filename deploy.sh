#!/usr/bin/env bash
# ============================================================
# GamePal 一键部署脚本（Docker Compose）
# 用法：bash deploy.sh
# 说明：构建 war → 启动 MySQL + Tomcat 容器 → 轮询 /health 直到 UP
# ============================================================
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$ROOT_DIR"

compose_cmd() {
  if docker compose version >/dev/null 2>&1; then
    docker compose "$@"
  else
    docker-compose "$@"
  fi
}

echo "[1/5] 检查环境变量文件 .env"
if [ ! -f .env ]; then
  echo "      未找到 .env，从 .env.example 复制，请先修改 MYSQL_ROOT_PASSWORD 后重跑"
  cp .env.example .env
  exit 1
fi

echo "[2/5] 构建 war（mvn -DskipTests package）"
mvn -DskipTests package

echo "[3/5] 构建镜像并启动容器"
compose_cmd up -d --build

echo "[4/5] 等待数据库健康检查通过"
for i in $(seq 1 30); do
  status="$(docker inspect -f '{{.State.Health.Status}}' "$(compose_cmd ps -q mysql)" 2>/dev/null || echo unknown)"
  echo "      mysql health = $status"
  [ "$status" = "healthy" ] && break
  sleep 3
done

echo "[5/5] 轮询应用健康检查 /health"
for i in $(seq 1 30); do
  body="$(curl -fsS http://localhost:8080/health 2>/dev/null || true)"
  if echo "$body" | grep -q '"status":"UP"'; then
    echo "      应用已就绪：$body"
    echo "部署完成，访问 http://localhost:8080/"
    exit 0
  fi
  echo "      等待应用启动... ($i/30)"
  sleep 3
done

echo "应用未在预期时间内就绪，请执行：docker compose logs -f app"
exit 1
