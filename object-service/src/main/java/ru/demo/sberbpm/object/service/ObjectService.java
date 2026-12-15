package ru.demo.sberbpm.object.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.demo.sberbpm.object.dto.ObjectCard;
import ru.demo.sberbpm.object.dto.ObjectCardFull;
import ru.demo.sberbpm.object.dto.ObjectFilter;
import ru.demo.sberbpm.object.exception.ObjectNotFoundException;
import ru.demo.sberbpm.object.mapper.ObjectMapper;
import ru.demo.sberbpm.object.repository.ObjectRepository;
import ru.demo.sberbpm.object.repository.ObjectSpecifications;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ObjectService {

    private final ObjectRepository repository;
    private final ObjectMapper mapper;

    public Page<ObjectCard> search(ObjectFilter filter) {
        return repository.findAll(ObjectSpecifications.byFilter(filter), pageable(filter))
                .map(mapper::toCard);
    }

    public ObjectCardFull get(Long id) {
        return repository.findById(id)
                .map(mapper::toFullCard)
                .orElseThrow(() -> new ObjectNotFoundException(id));
    }

    /** К выбранной сортировке добавляется id, чтобы при равных значениях страницы не «плавали». */
    private Pageable pageable(ObjectFilter filter) {
        Sort sort = Sort.by(filter.getSortDirection(), filter.getSortBy().name())
                .and(Sort.by(filter.getSortDirection(), "id"));
        return PageRequest.of(filter.getPageNumber(), filter.getPageSize(), sort);
    }
}
