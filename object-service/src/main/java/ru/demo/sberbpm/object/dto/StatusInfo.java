package ru.demo.sberbpm.object.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.demo.sberbpm.object.entity.ObjectStatus;

@Schema(description = "Статус объекта")
public record StatusInfo(
        @Schema(description = "Код статуса") ObjectStatus code,
        @Schema(description = "Описание", example = "В работе") String description) {
}
