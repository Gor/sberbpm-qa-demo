package ru.demo.sberbpm.object.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Служебная информация ответа")
public record Metadata(
        @Schema(description = "Сообщение об ошибке") String message) {
}
