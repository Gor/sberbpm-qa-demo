package ru.demo.sberbpm.object.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import ru.demo.sberbpm.object.entity.ObjectStatus;

/** Параметры запроса GET /v1/object. Значения по умолчанию заданы здесь же. */
@Getter
@Setter
public class ObjectFilter {

    @Size(max = 100, message = "длина не должна превышать 100 символов")
    @Schema(description = "Поиск по подстроке в полях: название, проблема/наблюдение, корневые причины, предложение/решение",
            maxLength = 100)
    private String name;

    @Schema(description = "Идентификаторы объектов")
    private List<Long> objectsIds;

    @Schema(description = "Идентификаторы источников")
    private List<Long> sourcesIds;

    @Schema(description = "Идентификаторы процессов")
    private List<Long> processesIds;

    @Schema(description = "Код процесса (точное совпадение), например PRC-08")
    private String processCode;

    @Schema(description = "Идентификаторы клиентских путей")
    private List<Long> cjIds;

    @Schema(description = "Идентификаторы владельцев")
    private List<Long> ownerIds;

    @Schema(description = "Идентификаторы авторов")
    private List<Long> creatorIds;

    @Schema(description = "Идентификаторы сценариев")
    private List<Long> scenarioIds;

    @Schema(description = "Статусы объектов")
    private List<ObjectStatus> statuses;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "Дата создания не раньше (включительно), ГГГГ-ММ-ДД")
    private LocalDate createDateFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "Дата создания не позже (включительно), ГГГГ-ММ-ДД")
    private LocalDate createDateTo;

    @Min(value = 0, message = "не может быть отрицательным")
    @Schema(description = "Номер страницы, с нуля", defaultValue = "0")
    private int pageNumber = 0;

    @Min(value = 1, message = "должен быть от 1 до 100")
    @Max(value = 100, message = "должен быть от 1 до 100")
    @Schema(description = "Размер страницы", defaultValue = "20", minimum = "1", maximum = "100")
    private int pageSize = 20;

    @NotNull(message = "не может быть пустым")
    @Schema(description = "Поле сортировки", defaultValue = "createdAt",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private ObjectSortField sortBy = ObjectSortField.createdAt;

    @NotNull(message = "не может быть пустым")
    @Schema(description = "Направление сортировки", defaultValue = "DESC",
            requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Sort.Direction sortDirection = Sort.Direction.DESC;
}
