#!/usr/bin/env bash
# Готовит машину к воркшопу и поднимает стенд одной командой.
#   ./setup.sh                          стенд на 8090, база на 5490
#   PORT=8091 DB_PORT=5491 ./setup.sh   другие порты
# Ставит только то, чего нет: Java 17, Node.js 22.12+, pnpm, Python 3.9+ с pytest и requests.
# macOS — через Homebrew (если его нет, ставит и его). Linux — Ubuntu 22.04+ или Debian 12, через apt, нужен sudo; на Linux скрипт не проверен.
# pnpm 10.20.0 — через npm, как закреплено в frontend/package.json.
# Агента (Claude Code или Codex) не ставит: для него нужен аккаунт.
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")"

say() { printf '\n==> %s\n' "$*"; }

is_java17() { [ -x "$1/bin/javac" ] && "$1/bin/javac" -version 2>&1 | grep -q '^javac 17\.'; }
have_java17() {
  for home in "${JAVA_HOME:-}" \
              "$( (/usr/libexec/java_home -v 17 2>/dev/null) || true)" \
              /opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
              /usr/local/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
              /usr/lib/jvm/*17*; do
    is_java17 "$home" && return 0
  done
  return 1
}
# Node.js 22.12 или новее
have_node() {
  command -v node >/dev/null || return 1
  node -e 'const [a,b]=process.versions.node.split(".").map(Number); process.exit(a>22||(a===22&&b>=12)?0:1)'
}
# ensurepip, а не venv: на Debian и Ubuntu venv есть и без пакета python3-venv, но окружение без него не создаётся
have_python() { command -v python3 >/dev/null && python3 -c 'import sys, ensurepip; sys.exit(0 if sys.version_info>=(3,9) else 1)' 2>/dev/null; }
# pnpm 10: проект закреплён на pnpm@10.20.0, а Homebrew ставит новее
have_pnpm() { command -v pnpm >/dev/null && [ "$(pnpm --version 2>/dev/null | cut -d. -f1)" = 10 ]; }

missing=()
have_java17 || missing+=(java17)
have_node   || missing+=(node)
have_pnpm  || missing+=(pnpm)
have_python || missing+=(python)
command -v git  >/dev/null || missing+=(git)
command -v lsof >/dev/null || missing+=(lsof)
command -v curl >/dev/null || missing+=(curl)

case "$(uname -s)" in
  Darwin)
    # Homebrew нужен, только если не хватает чего-то кроме pnpm: pnpm ставится через npm
    need_brew=0
    for m in ${missing[@]+"${missing[@]}"}; do case "$m" in java17|node|python|git) need_brew=1 ;; *) ;; esac; done
    if [ "$need_brew" = 1 ]; then
      if ! command -v brew >/dev/null; then
        for b in /opt/homebrew/bin/brew /usr/local/bin/brew; do [ -x "$b" ] && eval "$("$b" shellenv)" && break; done
      fi
      if ! command -v brew >/dev/null; then
        say "Ставлю Homebrew — он спросит пароль от компьютера"
        /bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
        for b in /opt/homebrew/bin/brew /usr/local/bin/brew; do
          [ -x "$b" ] || continue
          eval "$("$b" shellenv)"
          # Без этой строки в новом терминале не будет node и pnpm
          line="eval \"\$($b shellenv)\""
          grep -qsF "$line" "$HOME/.zprofile" || echo "$line" >> "$HOME/.zprofile"
          break
        done
      fi
      pkgs=()
      for m in "${missing[@]}"; do
        case "$m" in
          java17) pkgs+=(openjdk@17) ;;
          node)   pkgs+=(node) ;;
          python) pkgs+=(python) ;;
          git)    pkgs+=(git) ;;
          *) ;;  # lsof и curl в macOS есть всегда
        esac
      done
      if [ ${#pkgs[@]} -gt 0 ]; then
        say "Ставлю через Homebrew: ${pkgs[*]}"
        brew install "${pkgs[@]}"
      fi
    fi
    if [ ${#missing[@]} -gt 0 ]; then
      if ! have_pnpm; then
        say "Ставлю pnpm 10 через npm"
        npm install -g pnpm@10.20.0
      fi
    fi
    ;;
  Linux)
    if [ ${#missing[@]} -gt 0 ]; then
      command -v apt-get >/dev/null || {
        echo "Автоустановка есть только для Ubuntu и Debian. Поставь сам: Java 17, Node.js 22.12+, pnpm, Python 3.9+ с venv, git, lsof, curl — и запусти ./setup.sh снова."
        exit 1
      }
      say "Ставлю через apt — нужен пароль sudo"
      sudo apt-get update -q
      sudo apt-get install -y -q openjdk-17-jdk python3 python3-venv git lsof curl ca-certificates
      if ! have_node; then
        say "Ставлю Node.js 22 из NodeSource"
        curl -fsSL https://deb.nodesource.com/setup_22.x | sudo -E bash -
        sudo apt-get install -y -q nodejs
      fi
      have_pnpm || sudo npm install -g pnpm@10.20.0
    fi
    ;;
  *)
    echo "Нужна macOS или Linux. На Windows проект не проверен."
    exit 1
    ;;
esac

# Проверяем, что всё на месте, прежде чем собирать
fail=()
have_java17 || fail+=("Java 17")
have_node   || fail+=("Node.js 22.12+")
have_pnpm   || fail+=("pnpm 10")
have_python || fail+=("Python 3.9+ с venv")
if [ ${#fail[@]} -gt 0 ]; then
  echo "Не получилось поставить: ${fail[*]}. Поставь вручную и запусти ./setup.sh снова."
  exit 1
fi

if [ ! -x .venv/bin/pytest ]; then
  say "Готовлю окружение для автотестов: .venv с pytest и requests"
  python3 -m venv .venv
  .venv/bin/pip install -q pytest requests
fi

# Собираем здесь, а не в restart.sh: он ждёт сервер 120 секунд, а первая сборка с загрузкой библиотек дольше.
# run.sh потом видит свежую сборку и сразу запускает сервер
say "Собираю экран. Первый раз качаются библиотеки — несколько минут"
# Та же версия pnpm, что в run.sh и в packageManager package.json
(cd frontend && npx -y pnpm@10.20.0 install --frozen-lockfile && ./node_modules/.bin/rsbuild build >/dev/null)

say "Собираю сервер. Первый раз качаются библиотеки — несколько минут"
# shellcheck source=java17.sh
source ./java17.sh
rm -rf object-service/target/classes
(cd object-service && ./mvnw -q package -DskipTests)

say "Запускаю стенд"
./restart.sh

port="${PORT:-8090}"
say "Готово"
echo "Реестр: http://localhost:$port"
echo "Swagger: http://localhost:$port/swagger-ui"
agents=""
command -v claude >/dev/null && agents="Claude Code"
command -v codex  >/dev/null && agents="${agents:+$agents и }Codex"
if [ -n "$agents" ]; then
  echo "Агент: $agents — откройте его в этой папке."
else
  echo "Агента не нашёл: Claude Code или Codex ставятся отдельно, нужен аккаунт. Без агента на воркшопе можно смотреть экран ведущего."
fi
