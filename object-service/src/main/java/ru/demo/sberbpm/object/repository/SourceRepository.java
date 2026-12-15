package ru.demo.sberbpm.object.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.demo.sberbpm.object.entity.Source;

public interface SourceRepository extends JpaRepository<Source, Long> {
}
