# Тест-кейсы: поиск

Раздел: `docs/business-logic.md`, «Область: search». Общие кейсы проекта до задачи «Полнотекстовый поиск». Кейсы задачи пишутся в `docs/tasks/full-text-search/cases.md` и после приёмки вливаются сюда.

### tc-search-substring · часть слова находит карточку
- Сценарий: —
- Данные: data-default
- Шаги: 1) `curl -G --data-urlencode "name=согл" http://localhost:8090/v1/object` 2) посмотреть `content`
- Ожидаемый результат: 200, в `content` есть OBJ-1042 «Согласование договора»
- Проверка: API
- Автотест: —
- Наборы: —
