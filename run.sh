#!/usr/bin/env bash
# Собирает и запускает мок SberBPM одной командой. Остановить — Ctrl+C.
#   ./run.sh                          реестр на 8090, база на 5490
#   PORT=8091 DB_PORT=5491 ./run.sh   вторая копия рядом с первой
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")"
export PORT="${PORT:-8090}" DB_PORT="${DB_PORT:-5490}"

source ./java17.sh

for port in "$PORT" "$DB_PORT"; do
  if lsof -nP -iTCP:"$port" -sTCP:LISTEN >/dev/null 2>&1; then
    echo "Порт $port занят. Останови прошлый запуск (Ctrl+C) или выбери другие: PORT=8091 DB_PORT=5491 ./run.sh"
    echo "Кто занял порт: lsof -nP -iTCP:$port -sTCP:LISTEN"
    exit 1
  fi
done

# Пересобираем только то, что изменилось после прошлой сборки. Удалённый файл виден по дате папки
changed() { [ ! -e "$1" ] || [ -n "$(find "${@:2}" -newer "$1" -print -quit)" ]; }

if changed frontend/dist/index.html frontend/src frontend/package.json frontend/rsbuild.config.ts; then
  command -v npx >/dev/null || { echo "Нужен Node.js 22.12 или новее. macOS: brew install node"; exit 1; }
  echo "Собираю реестр…"
  changed frontend/node_modules/.modules.yaml frontend/package.json frontend/pnpm-lock.yaml && (cd frontend && npx -y pnpm@10.20.0 install)
  (cd frontend && ./node_modules/.bin/rsbuild build >/dev/null)
fi

jar() { ls object-service/target/*.jar 2>/dev/null | head -1; }
if changed "$(jar)" object-service/src/main object-service/pom.xml; then
  echo "Собираю сервер…"
  # Без этого в сборку попадают уже удалённые файлы, например миграции базы
  rm -rf object-service/target/classes
  (cd object-service && ./mvnw -q package -DskipTests)
fi

export FRONTEND_DIST="$PWD/frontend/dist"
exec "$JAVA_HOME/bin/java" -jar "$(jar)"
