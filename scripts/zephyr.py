#!/usr/bin/env python3
"""Выгрузка тест-кейсов в csv для импорта в Zephyr Scale.

    python3 scripts/zephyr.py                          кейсы docs/qa/cases/*.md → docs/qa/zephyr.csv
    python3 scripts/zephyr.py --task full-text-search  кейсы «Добавлено» и «Изменено» из docs/tasks/<задача>/cases.md
                                                       → docs/tasks/<задача>/zephyr.csv

Кейс — одна или несколько строк, по строке на шаг («1) … 2) …» из поля «Шаги»). В строках продолжения
поля кейса пустые: так Zephyr Scale понимает многошаговый кейс. Ожидаемое — строка «Тогда» сценария
из docs/business-logic.md на момент выгрузки (плюс «Данные: …» из частей кейса), у последнего шага.
Файл руками не правят: источник правды — md кейсов и business-logic.md.
Только стандартная библиотека, Python 3.9.
"""
import argparse
import csv
import glob
import os
import re
import sys

from coverage import REF, ROOT, read

COLUMNS = ["Name", "Objective", "Precondition", "Folder", "Labels",
           "Test Script (Step-by-Step) - Step",
           "Test Script (Step-by-Step) - Test Data",
           "Test Script (Step-by-Step) - Expected Result"]
FIELDS = {"Сценарий": "scenario", "Данные": "data", "Шаги": "steps",
          "Ожидаемый результат": "expected", "Наборы": "sets"}


def parse_logic(path):
    """Возвращает {(требование, сценарий): {"Дано": …, "Тогда": …}}."""
    result, req, cur = {}, None, None
    for line in read(path):
        m = re.match(r"^- Имя:\s*`(req-[\w-]+)`", line)
        if m:
            req = m.group(1)
            continue
        if line.startswith("### Требование:"):
            req, cur = None, None
            continue
        m = re.match(r"^#### Сценарий:\s*(.+?)\s*$", line)
        if m and req:
            cur = result.setdefault((req, m.group(1)), {})
            continue
        if line.startswith("#"):
            cur = None
            continue
        m = re.match(r"^- (Дано|Когда|Тогда):\s*(.*?)\s*$", line)
        if m and cur is not None:
            cur[m.group(1)] = m.group(2)
    return result


def parse_data(path):
    """Возвращает {имя набора: описание из заголовка «### data-… · описание»}."""
    out = {}
    if os.path.exists(path):
        for line in read(path):
            m = re.match(r"^### (data-[\w-]+)\s*·\s*(.*?)\s*$", line)
            if m:
                out[m.group(1)] = m.group(2)
    return out


def parse_cases(lines):
    """Кейсы файла: словарь с name, title, section и полями из FIELDS."""
    cases, current, section = [], None, None
    for line in lines:
        m = re.match(r"^## (.+?)\s*$", line)
        if m:
            section, current = m.group(1), None
            continue
        m = re.match(r"^### (tc-[\w-]+)\s*·\s*(.*?)\s*$", line)
        if m:
            current = {"name": m.group(1), "title": m.group(2), "section": section}
            cases.append(current)
            continue
        if current is not None:
            m = re.match(r"^- ([^:]+):\s*(.*?)\s*$", line)
            if m and m.group(1) in FIELDS:
                current[FIELDS[m.group(1)]] = m.group(2)
    return cases


def split_steps(text):
    """«1) a 2) b» → ["a", "b"]; номера должны идти подряд, иначе «N)» — часть текста шага."""
    marks, want = [], 1
    for m in re.finditer(r"(?:^|\s)(\d+)\)\s", text or ""):
        if int(m.group(1)) == want:
            marks.append(m)
            want += 1
    if not marks:
        return [text] if text else [""]
    return [text[m.end():(marks[i + 1].start() if i + 1 < len(marks) else len(text))].strip()
            for i, m in enumerate(marks)]


def dash(value):
    return "" if value in (None, "—", "-") else value


def case_rows(c, area, logic, data_desc, warn):
    ref = REF.match(c.get("scenario") or "")
    scen = logic.get((ref.group(1), ref.group(2))) if ref else None
    expected_raw = c.get("expected") or ""
    if scen and expected_raw.startswith("по сценарию"):
        expected = scen.get("Тогда", "")
        m = re.match(r"^по сценарию,\s*части:\s*(.+)$", expected_raw)
        if m:
            expected += "\nДанные: " + m.group(1)
    else:
        expected = expected_raw
        warn("%s: ожидаемое не «по сценарию» или сценарий не найден — взят текст поля как есть" % c["name"])

    objective = ""
    if ref:
        objective = "%s · «%s»" % (ref.group(1), ref.group(2))
        if scen and scen.get("Дано"):
            objective += "\nДано: " + scen["Дано"]

    data = dash(c.get("data"))
    precond = data
    if data in data_desc:
        precond = "%s · %s" % (data, data_desc[data])
    labels = [area] + [s.strip() for s in dash(c.get("sets") or "").split(",") if s.strip()]

    steps = split_steps(c.get("steps"))
    rows = []
    for i, step in enumerate(steps):
        last = i == len(steps) - 1
        head = (["%s · %s" % (c["name"], c["title"]), objective, precond, "SberBPM/" + area, ",".join(labels)]
                if i == 0 else [""] * 5)
        rows.append(head + [step, "", expected if last else ""])
    return rows


def export(files, logic, data_desc, out_path):
    def warn(msg):
        print("предупреждение: " + msg, file=sys.stderr)

    rows, n = [], 0
    for path, area, only in files:
        for c in parse_cases(read(path)):
            if only and c["section"] not in only:
                continue
            rows += case_rows(c, area, logic, data_desc, warn)
            n += 1
    with open(out_path, "w", encoding="utf-8-sig", newline="") as f:
        w = csv.writer(f, delimiter=",", quoting=csv.QUOTE_MINIMAL, lineterminator="\n")
        w.writerow(COLUMNS)
        w.writerows(rows)
    print("выгружено %d кейсов, %d строк → %s" % (n, len(rows), os.path.relpath(out_path, ROOT)))


def main():
    ap = argparse.ArgumentParser(description="Выгрузка кейсов в csv для Zephyr Scale")
    ap.add_argument("--task", help="имя папки задачи в docs/tasks/")
    args = ap.parse_args()

    logic = parse_logic(os.path.join(ROOT, "docs", "business-logic.md"))
    data_desc = parse_data(os.path.join(ROOT, "docs", "qa", "data.md"))
    if args.task:
        path = os.path.join(ROOT, "docs", "tasks", args.task, "cases.md")
        if not os.path.exists(path):
            print("Нет файла кейсов задачи: docs/tasks/%s/cases.md" % args.task)
            return 1
        files = [(path, args.task, ("Добавлено", "Изменено"))]
        out = os.path.join(ROOT, "docs", "tasks", args.task, "zephyr.csv")
    else:
        files = [(p, os.path.splitext(os.path.basename(p))[0], None)
                 for p in sorted(glob.glob(os.path.join(ROOT, "docs", "qa", "cases", "*.md")))]
        out = os.path.join(ROOT, "docs", "qa", "zephyr.csv")
    export(files, logic, data_desc, out)
    return 0


if __name__ == "__main__":
    sys.exit(main())
