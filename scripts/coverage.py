#!/usr/bin/env python3
"""Сверка сценариев docs/business-logic.md и тест-кейсов.

    python3 scripts/coverage.py                          общие кейсы docs/qa/cases/*.md
    python3 scripts/coverage.py --task full-text-search  плюс кейсы задачи docs/tasks/<задача>/cases.md

Три проверки:
  1. у каждого сценария есть кейс или строка «- без кейса: req-… · «…» — причина»;
  2. поле «Сценарий» кейса ведёт на существующее требование и сценарий;
  3. «Ожидаемый результат» начинается с «по сценарию».

Кейсы задачи: «## Добавлено» и «## Изменено» считаются, «Изменено» заменяет одноимённый общий кейс,
«## Убрано» убирает кейс с таким именем из общих. Код выхода: 0 — «ок», 1 — есть нарушения.
Только стандартная библиотека, Python 3.9.
"""
import argparse
import glob
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
REF = re.compile(r"^(req-[\w-]+)\s*·\s*«(.+?)»\s*$")


def read(path):
    with open(path, encoding="utf-8") as f:
        return f.read().splitlines()


def parse_logic(path):
    """Возвращает множество пар (требование, заголовок сценария)."""
    scenarios, req = set(), None
    for line in read(path):
        m = re.match(r"^- Имя:\s*`(req-[\w-]+)`", line)
        if m:
            req = m.group(1)
            continue
        if line.startswith("### Требование:"):
            req = None
            continue
        m = re.match(r"^#### Сценарий:\s*(.+?)\s*$", line)
        if m and req:
            scenarios.add((req, m.group(1)))
    return scenarios


def parse_cases(lines, section_of=None):
    """Возвращает (кейсы, строки «без кейса»). Кейс — словарь; section — раздел «## …» файла задачи."""
    cases, skipped, current, section = [], [], None, None
    for line in lines:
        m = re.match(r"^## (.+?)\s*$", line)
        if m:
            section, current = m.group(1), None
            continue
        m = re.match(r"^### (tc-[\w-]+)\s*·\s*(.*)$", line)
        if m:
            current = {"name": m.group(1), "title": m.group(2), "scenario": None, "expected": None, "section": section}
            cases.append(current)
            continue
        m = re.match(r"^- без кейса:\s*(.+?)\s*—\s*\S.*$", line)
        if m:
            skipped.append(m.group(1))
            continue
        if current is not None:
            m = re.match(r"^- Сценарий:\s*(.*?)\s*$", line)
            if m:
                current["scenario"] = m.group(1)
            m = re.match(r"^- Ожидаемый результат:\s*(.*?)\s*$", line)
            if m:
                current["expected"] = m.group(1)
    return cases, skipped


def main():
    ap = argparse.ArgumentParser(description="Сверка сценариев бизнес-логики и тест-кейсов")
    ap.add_argument("--task", help="имя папки задачи в docs/tasks/")
    args = ap.parse_args()

    scenarios = parse_logic(os.path.join(ROOT, "docs", "business-logic.md"))
    cases, skipped = [], []
    for path in sorted(glob.glob(os.path.join(ROOT, "docs", "qa", "cases", "*.md"))):
        c, s = parse_cases(read(path))
        cases += c
        skipped += s

    if args.task:
        path = os.path.join(ROOT, "docs", "tasks", args.task, "cases.md")
        if not os.path.exists(path):
            print("Нет файла кейсов задачи: docs/tasks/%s/cases.md" % args.task)
            return 1
        task_cases, task_skipped = parse_cases(read(path))
        skipped += task_skipped
        removed = {c["name"] for c in task_cases if c["section"] == "Убрано"}
        changed = {c["name"] for c in task_cases if c["section"] == "Изменено"}
        counted = [c for c in task_cases if c["section"] in ("Добавлено", "Изменено")]
        cases = [c for c in cases if c["name"] not in removed and c["name"] not in changed] + counted

    problems, covered = [], set()
    for c in cases:
        ref = REF.match(c["scenario"] or "")
        if not ref:
            problems.append("Кейс %s: поле «Сценарий» не ведёт на сценарий (там «%s»)" % (c["name"], c["scenario"] or "пусто"))
        elif (ref.group(1), ref.group(2)) not in scenarios:
            problems.append("Кейс %s: сценария %s · «%s» нет в business-logic.md" % (c["name"], ref.group(1), ref.group(2)))
        else:
            covered.add((ref.group(1), ref.group(2)))
        if not (c["expected"] or "").startswith("по сценарию"):
            problems.append("Кейс %s: ожидаемый результат не начинается с «по сценарию»: «%s»" % (c["name"], c["expected"] or "пусто"))

    for line in skipped:
        ref = REF.match(line)
        if ref:
            covered.add((ref.group(1), ref.group(2)))
    for req, title in sorted(scenarios - covered):
        problems.append("Сценарий %s · «%s»: нет ни кейса, ни строки «без кейса»" % (req, title))

    if problems:
        print("\n".join(problems))
        return 1
    print("ок: %d сценариев, %d кейсов" % (len(scenarios), len(cases)))
    return 0


if __name__ == "__main__":
    sys.exit(main())
