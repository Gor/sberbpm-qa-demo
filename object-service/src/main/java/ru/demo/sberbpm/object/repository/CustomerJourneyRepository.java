package ru.demo.sberbpm.object.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.demo.sberbpm.object.entity.CustomerJourney;

public interface CustomerJourneyRepository extends JpaRepository<CustomerJourney, Long> {
}
