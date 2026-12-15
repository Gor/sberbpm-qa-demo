#!/usr/bin/env bash
# Тесты сервера. Запущенному моку не мешают: база у тестов своя.
#   ./test.sh                          все тесты
#   ./test.sh -Dtest=ObjectSearchTest  один класс
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")"
source ./java17.sh
cd object-service
# Без этого тесты видят уже удалённые файлы, например миграции базы
rm -rf target/classes target/test-classes
exec ./mvnw test "$@"
