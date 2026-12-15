package ru.demo.sberbpm.object.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.demo.sberbpm.object.dto.ObjectCardFull;
import ru.demo.sberbpm.object.dto.ObjectFilter;
import ru.demo.sberbpm.object.dto.ObjectPageResponseObjectCard;
import ru.demo.sberbpm.object.service.ObjectService;

@RestController
@RequestMapping("/v1/object")
@RequiredArgsConstructor
@Tag(name = "Объекты", description = "Реестр объектов: предложения по улучшению процессов")
public class ObjectController {

    private final ObjectService service;

    @GetMapping
    @Operation(summary = "Список объектов",
            description = "Объекты с фильтрами, поиском по параметру name, сортировкой и постраничной выдачей. "
                    + "Все заданные фильтры соединяются по «И»; внутри одного фильтра-списка достаточно любого значения.")
    public ObjectPageResponseObjectCard list(@ParameterObject @Valid ObjectFilter filter) {
        return ObjectPageResponseObjectCard.of(service.search(filter));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Карточка объекта",
            description = "Полная карточка: поля списка, а также проблема, корневые причины, решение, эффект и сценарий.")
    public ObjectCardFull get(@Parameter(description = "Идентификатор объекта", example = "42") @PathVariable Long id) {
        return service.get(id);
    }
}
