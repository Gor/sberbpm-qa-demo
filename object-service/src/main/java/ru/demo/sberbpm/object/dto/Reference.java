package ru.demo.sberbpm.object.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Элемент справочника: источник, клиентский путь или сценарий")
public record Reference(
        @Schema(description = "Идентификатор") Long id,
        @Schema(description = "Название") String name) {
}
