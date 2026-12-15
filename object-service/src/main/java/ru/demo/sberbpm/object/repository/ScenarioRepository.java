package ru.demo.sberbpm.object.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.demo.sberbpm.object.entity.Scenario;

public interface ScenarioRepository extends JpaRepository<Scenario, Long> {
}
