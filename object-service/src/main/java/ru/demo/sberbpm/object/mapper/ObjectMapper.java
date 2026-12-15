package ru.demo.sberbpm.object.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.demo.sberbpm.object.dto.EmployeeRef;
import ru.demo.sberbpm.object.dto.ObjectCard;
import ru.demo.sberbpm.object.dto.ObjectCardFull;
import ru.demo.sberbpm.object.dto.ProcessRef;
import ru.demo.sberbpm.object.dto.Reference;
import ru.demo.sberbpm.object.dto.StatusInfo;
import ru.demo.sberbpm.object.entity.CustomerJourney;
import ru.demo.sberbpm.object.entity.Employee;
import ru.demo.sberbpm.object.entity.ObjectEntity;
import ru.demo.sberbpm.object.entity.ObjectStatus;
import ru.demo.sberbpm.object.entity.Process;
import ru.demo.sberbpm.object.entity.Scenario;
import ru.demo.sberbpm.object.entity.Source;

@Mapper
public interface ObjectMapper {

    @Mapping(target = "statusDescription", source = "status.description")
    @Mapping(target = "creatorEmployee", source = "creator")
    @Mapping(target = "ownerEmployee", source = "owner")
    @Mapping(target = "customerJourney", source = "process.customerJourney")
    ObjectCard toCard(ObjectEntity entity);

    @Mapping(target = "statusDescription", source = "status.description")
    @Mapping(target = "creatorEmployee", source = "creator")
    @Mapping(target = "ownerEmployee", source = "owner")
    @Mapping(target = "customerJourney", source = "process.customerJourney")
    ObjectCardFull toFullCard(ObjectEntity entity);

    Reference toReference(Source source);

    Reference toReference(CustomerJourney customerJourney);

    Reference toReference(Scenario scenario);

    EmployeeRef toEmployeeRef(Employee employee);

    ProcessRef toProcessRef(Process process);

    default StatusInfo toStatusInfo(ObjectStatus status) {
        return new StatusInfo(status, status.getDescription());
    }
}
