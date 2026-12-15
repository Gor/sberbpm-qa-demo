package ru.demo.sberbpm.object.repository;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;
import ru.demo.sberbpm.object.dto.ObjectFilter;
import ru.demo.sberbpm.object.entity.ObjectEntity;

/** Условия отбора объектов. Весь поиск по параметру name находится в {@link #nameContains}. */
public final class ObjectSpecifications {

    private static final char ESCAPE = '\\';

    private ObjectSpecifications() {
    }

    /** Все заданные фильтры соединяются по «И»; пустой фильтр не ограничивает выборку. */
    public static Specification<ObjectEntity> byFilter(ObjectFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(filter.getName())) {
                predicates.add(nameContains(filter.getName()).toPredicate(root, query, cb));
            }
            if (!isEmpty(filter.getObjectsIds())) {
                predicates.add(root.get("id").in(filter.getObjectsIds()));
            }
            if (!isEmpty(filter.getSourcesIds())) {
                predicates.add(root.get("source").get("id").in(filter.getSourcesIds()));
            }
            if (!isEmpty(filter.getProcessesIds())) {
                predicates.add(root.get("process").get("id").in(filter.getProcessesIds()));
            }
            if (StringUtils.hasText(filter.getProcessCode())) {
                predicates.add(cb.equal(root.get("process").get("code"), filter.getProcessCode().strip()));
            }
            if (!isEmpty(filter.getCjIds())) {
                predicates.add(root.get("process").get("customerJourney").get("id").in(filter.getCjIds()));
            }
            if (!isEmpty(filter.getOwnerIds())) {
                predicates.add(root.get("owner").get("id").in(filter.getOwnerIds()));
            }
            if (!isEmpty(filter.getCreatorIds())) {
                predicates.add(root.get("creator").get("id").in(filter.getCreatorIds()));
            }
            if (!isEmpty(filter.getScenarioIds())) {
                predicates.add(root.get("scenario").get("id").in(filter.getScenarioIds()));
            }
            if (!isEmpty(filter.getStatuses())) {
                predicates.add(root.get("status").in(filter.getStatuses()));
            }
            if (filter.getCreateDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), filter.getCreateDateFrom().atStartOfDay()));
            }
            if (filter.getCreateDateTo() != null) {
                // Дата «по» включительно: берём всё до начала следующего дня
                LocalDate nextDay = filter.getCreateDateTo().plusDays(1);
                predicates.add(cb.lessThan(root.get("createdAt"), nextDay.atStartOfDay()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Подстрока без учёта регистра в названии, проблеме, корневых причинах и решении (любое из полей).
     * Запрос целиком считается одной подстрокой: пробелы внутри не разделяют слова,
     * а символы {@code %}, {@code _} и {@code \} ищутся буквально.
     */
    public static Specification<ObjectEntity> nameContains(String query) {
        String pattern = "%" + escapeLike(query.strip().toLowerCase(Locale.ROOT)) + "%";
        return (root, q, cb) -> cb.or(
                cb.like(cb.lower(root.get("name")), pattern, ESCAPE),
                cb.like(cb.lower(root.get("problem")), pattern, ESCAPE),
                cb.like(cb.lower(root.get("rootCause")), pattern, ESCAPE),
                cb.like(cb.lower(root.get("solution")), pattern, ESCAPE));
    }

    static String escapeLike(String text) {
        return text
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

    private static boolean isEmpty(List<?> values) {
        return values == null || values.isEmpty();
    }
}
