package ru.demo.sberbpm.object.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Полная карточка объекта")
public class ObjectCardFull extends ObjectCard {

    @Schema(description = "Проблема / наблюдение")
    private String problem;

    @Schema(description = "Корневые причины")
    private String rootCause;

    @Schema(description = "Предложение / решение")
    private String solution;

    @Schema(description = "Эффект")
    private String effect;

    @Schema(description = "Сценарий")
    private Reference scenario;
}
