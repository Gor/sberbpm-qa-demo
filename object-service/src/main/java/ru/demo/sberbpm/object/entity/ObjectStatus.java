package ru.demo.sberbpm.object.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Статус объекта. Код хранится в базе, описание показывается пользователю. */
@Getter
@RequiredArgsConstructor
public enum ObjectStatus {
    NEW("Новый"),
    IN_PROGRESS("В работе"),
    UNDER_REVIEW("На рассмотрении"),
    APPROVED("Принят"),
    IMPLEMENTED("Внедрён"),
    REJECTED("Отклонён");

    private final String description;
}
