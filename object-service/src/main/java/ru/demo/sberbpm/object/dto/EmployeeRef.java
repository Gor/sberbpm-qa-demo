package ru.demo.sberbpm.object.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Сотрудник")
public record EmployeeRef(
        @Schema(description = "Идентификатор") Long id,
        @Schema(description = "ФИО") String fullName) {
}
