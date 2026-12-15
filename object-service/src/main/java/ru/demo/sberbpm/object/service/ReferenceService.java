package ru.demo.sberbpm.object.service;

import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.demo.sberbpm.object.dto.EmployeeRef;
import ru.demo.sberbpm.object.dto.ProcessRef;
import ru.demo.sberbpm.object.dto.Reference;
import ru.demo.sberbpm.object.dto.StatusInfo;
import ru.demo.sberbpm.object.entity.ObjectStatus;
import ru.demo.sberbpm.object.mapper.ObjectMapper;
import ru.demo.sberbpm.object.repository.CustomerJourneyRepository;
import ru.demo.sberbpm.object.repository.EmployeeRepository;
import ru.demo.sberbpm.object.repository.ProcessRepository;
import ru.demo.sberbpm.object.repository.ScenarioRepository;
import ru.demo.sberbpm.object.repository.SourceRepository;

/** Справочники для фильтров реестра. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReferenceService {

    private static final Sort BY_NAME = Sort.by("name");

    private final SourceRepository sources;
    private final ProcessRepository processes;
    private final CustomerJourneyRepository customerJourneys;
    private final EmployeeRepository employees;
    private final ScenarioRepository scenarios;
    private final ObjectMapper mapper;

    public List<Reference> sources() {
        return sources.findAll(BY_NAME).stream().map(mapper::toReference).toList();
    }

    public List<ProcessRef> processes() {
        return processes.findAll(Sort.by("code")).stream().map(mapper::toProcessRef).toList();
    }

    public List<Reference> customerJourneys() {
        return customerJourneys.findAll(BY_NAME).stream().map(mapper::toReference).toList();
    }

    public List<EmployeeRef> employees() {
        return employees.findAll(Sort.by("fullName")).stream().map(mapper::toEmployeeRef).toList();
    }

    public List<Reference> scenarios() {
        return scenarios.findAll(BY_NAME).stream().map(mapper::toReference).toList();
    }

    public List<StatusInfo> statuses() {
        return Arrays.stream(ObjectStatus.values()).map(mapper::toStatusInfo).toList();
    }
}
