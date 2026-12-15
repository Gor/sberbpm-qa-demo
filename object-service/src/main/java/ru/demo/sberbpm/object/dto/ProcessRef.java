package ru.demo.sberbpm.object.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Процесс")
public record ProcessRef(
        @Schema(description = "Идентификатор") Long id,
        @Schema(description = "Код процесса", example = "PRC-08") String code,
        @Schema(description = "Название") String name) {
}
