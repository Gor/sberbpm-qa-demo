package ru.demo.sberbpm.object.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.demo.sberbpm.object.dto.EmployeeRef;
import ru.demo.sberbpm.object.dto.ProcessRef;
import ru.demo.sberbpm.object.dto.Reference;
import ru.demo.sberbpm.object.dto.StatusInfo;
import ru.demo.sberbpm.object.service.ReferenceService;

@RestController
@RequiredArgsConstructor
@Tag(name = "Справочники", description = "Значения для фильтров реестра")
public class ReferenceController {

    private final ReferenceService service;

    @GetMapping("/v1/source")
    @Operation(summary = "Источники объектов")
    public List<Reference> sources() {
        return service.sources();
    }

    @GetMapping("/v1/process")
    @Operation(summary = "Процессы")
    public List<ProcessRef> processes() {
        return service.processes();
    }

    @GetMapping("/v1/customer-journey")
    @Operation(summary = "Клиентские пути")
    public List<Reference> customerJourneys() {
        return service.customerJourneys();
    }

    @GetMapping("/v1/employee")
    @Operation(summary = "Сотрудники: авторы и владельцы объектов")
    public List<EmployeeRef> employees() {
        return service.employees();
    }

    @GetMapping("/v1/scenario")
    @Operation(summary = "Сценарии")
    public List<Reference> scenarios() {
        return service.scenarios();
    }

    @GetMapping("/v1/status")
    @Operation(summary = "Статусы объектов", description = "Код статуса и его описание")
    public List<StatusInfo> statuses() {
        return service.statuses();
    }
}
