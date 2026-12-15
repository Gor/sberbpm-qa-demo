# Находит Java 17 и выставляет JAVA_HOME. Подключать: source ./java17.sh
# Java 17 — версия из стека команды; в системе по умолчанию может стоять другая
is_java17() { [ -x "$1/bin/javac" ] && "$1/bin/javac" -version 2>&1 | grep -q '^javac 17\.'; }
for home in "${JAVA_HOME:-}" \
            "$(/usr/libexec/java_home -v 17 2>/dev/null || true)" \
            /opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
            /usr/local/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
            /usr/lib/jvm/*17*; do
  if is_java17 "$home"; then export JAVA_HOME="$home"; found=1; break; fi
done
[ -n "${found:-}" ] || { echo "Нужна Java 17. macOS: brew install openjdk@17"; exit 1; }
unset found
