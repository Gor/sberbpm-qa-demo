package ru.demo.sberbpm.object.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import ru.demo.sberbpm.object.entity.ObjectEntity;

public interface ObjectRepository extends JpaRepository<ObjectEntity, Long>, JpaSpecificationExecutor<ObjectEntity> {

    /** Связи подгружаются тем же запросом, чтобы список не порождал запрос на каждую карточку. */
    @Override
    @EntityGraph(attributePaths = {"source", "creator", "owner", "process", "process.customerJourney"})
    Page<ObjectEntity> findAll(Specification<ObjectEntity> spec, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"source", "creator", "owner", "process", "process.customerJourney", "scenario"})
    Optional<ObjectEntity> findById(Long id);
}
