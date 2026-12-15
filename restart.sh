#!/usr/bin/env bash
# Перезапускает мок: останавливает прошлый запуск, запускает ./run.sh в фоне, ждёт ответа сервера.
#   ./restart.sh                          порты 8090 (сервер) и 5490 (база)
#   PORT=8091 DB_PORT=5491 ./restart.sh   вторая копия
# Лог сервера — server.log. База каждый раз создаётся заново.
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")"
export PORT="${PORT:-8090}" DB_PORT="${DB_PORT:-5490}"
started=$SECONDS

listeners() { lsof -t -nP -iTCP:"$1" -sTCP:LISTEN 2>/dev/null || true; }
busy() { [ -n "$(listeners "$PORT")$(listeners "$DB_PORT")" ]; }

# Останавливаем только мок: сервер (jar object-service) и его PostgreSQL. Чужой процесс на этих портах не трогаем
if busy; then
  for port in "$PORT" "$DB_PORT"; do
    for pid in $(listeners "$port"); do
      cmd="$(ps -o command= -p "$pid" || true)"
      # Процесс уже завершился: сервер при остановке сам гасит свою базу
      [ -n "$cmd" ] || continue
      case "$cmd" in
        *object-service*|*postgres*) echo "Останавливаю процесс $pid на порту $port" ; kill "$pid" 2>/dev/null || true ;;
        *) echo "Порт $port занят чужим процессом $pid: $cmd"; echo "Останови его сам или выбери другие порты: PORT=8091 DB_PORT=5491 ./restart.sh"; exit 1 ;;
      esac
    done
  done
  for _ in $(seq 1 60); do busy || break; sleep 0.5; done
  if busy; then
    echo "Порты $PORT и $DB_PORT не освободились за 30 секунд. Кто их держит: lsof -nP -iTCP:$PORT -iTCP:$DB_PORT -sTCP:LISTEN"
    exit 1
  fi
fi

nohup ./run.sh >server.log 2>&1 &
run_pid=$!
echo "Запускаю ./run.sh (процесс $run_pid), лог — server.log"

url="http://localhost:$PORT/v1/object"
for _ in $(seq 1 240); do
  if ! kill -0 "$run_pid" 2>/dev/null; then
    echo "run.sh завершился до старта сервера. Последние строки server.log:"; tail -n 20 server.log; exit 1
  fi
  [ "$(curl -s -o /dev/null -w '%{http_code}' "$url" || true)" = "200" ] && { echo "готово: $url отвечает, $((SECONDS - started)) с"; exit 0; }
  sleep 0.5
done
echo "Сервер не ответил 200 за 120 секунд. Последние строки server.log:"; tail -n 20 server.log
exit 1
