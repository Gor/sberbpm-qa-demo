package ru.demo.sberbpm.object.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import ru.demo.sberbpm.object.entity.ObjectStatus;

@Getter
@Setter
@Schema(description = "Карточка объекта в списке")
public class ObjectCard {

    @Schema(description = "Идентификатор", example = "42")
    private Long id;

    @Schema(description = "Код объекта", example = "OBJ-1042")
    private String code;

    @Schema(description = "Название", example = "Согласование договора")
    private String name;

    @Schema(description = "Код статуса")
    private ObjectStatus status;

    @Schema(description = "Описание статуса", example = "В работе")
    private String statusDescription;

    @Schema(description = "Общий рейтинг: сколько сотрудников поддержали предложение")
    private int ratingTotal;

    @Schema(description = "Моя оценка: 1, если я поддержал предложение, иначе 0")
    private int ratingMy;

    @Schema(description = "Дата и время создания")
    private LocalDateTime createdAt;

    @Schema(description = "Источник")
    private Reference source;

    @Schema(description = "Автор")
    private EmployeeRef creatorEmployee;

    @Schema(description = "Владелец")
    private EmployeeRef ownerEmployee;

    @Schema(description = "Процесс")
    private ProcessRef process;

    @Schema(description = "Клиентский путь, которому принадлежит процесс")
    private Reference customerJourney;
}
