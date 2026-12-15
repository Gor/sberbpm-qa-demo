package ru.demo.sberbpm.object.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.demo.sberbpm.object.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
}
