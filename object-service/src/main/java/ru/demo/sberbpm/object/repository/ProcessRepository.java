package ru.demo.sberbpm.object.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.demo.sberbpm.object.entity.Process;

public interface ProcessRepository extends JpaRepository<Process, Long> {
}
