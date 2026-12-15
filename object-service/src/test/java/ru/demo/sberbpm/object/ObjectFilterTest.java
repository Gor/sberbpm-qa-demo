package ru.demo.sberbpm.object;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Фильтры, страницы и сортировка GET /v1/object. */
class ObjectFilterTest extends AbstractApiTest {

    @Test
    @DisplayName("Без параметров: первая страница из 20 карточек, 64 всего, 4 страницы, новые сверху")
    void defaults() throws Exception {
        String json = body(objects());
        assertThat((List<?>) JsonPath.read(json, "$.content")).hasSize(20);
        assertThat((Integer) JsonPath.read(json, "$.totalElements")).isEqualTo(64);
        assertThat((Integer) JsonPath.read(json, "$.totalPages")).isEqualTo(4);
        assertThat((Boolean) JsonPath.read(json, "$.first")).isTrue();
        assertThat((Boolean) JsonPath.read(json, "$.last")).isFalse();
        assertThat((String) JsonPath.read(json, "$.content[0].code")).isEqualTo("OBJ-1042");
    }

    @Test
    @DisplayName("В успешном ответе нет metadata, а в карточке списка нет полных полей")
    void listCardShape() throws Exception {
        String json = body(objects("pageSize", "1"));
        Map<String, Object> page = JsonPath.read(json, "$");
        assertThat(page).doesNotContainKey("metadata");

        Map<String, Object> card = JsonPath.read(json, "$.content[0]");
        assertThat(card.keySet()).containsExactlyInAnyOrder("id", "code", "name", "status", "statusDescription",
                "ratingTotal", "ratingMy", "createdAt", "source", "creatorEmployee", "ownerEmployee", "process", "customerJourney");
        assertThat(card.get("statusDescription")).isEqualTo("В работе");
        assertThat(JsonPath.<Map<String, Object>>read(card, "$.process")).containsKeys("id", "code", "name");
        assertThat(JsonPath.<Map<String, Object>>read(card, "$.creatorEmployee")).containsKeys("id", "fullName");
        assertThat(JsonPath.<Map<String, Object>>read(card, "$.customerJourney")).containsKeys("id", "name");
    }

    @Test
    @DisplayName("Четыре страницы по 20: на последней четыре карточки, все 64 разные")
    void paging() throws Exception {
        List<String> all = new ArrayList<>();
        for (int page = 0; page < 4; page++) {
            String json = body(objects("pageNumber", String.valueOf(page)));
            all.addAll(JsonPath.read(json, "$.content[*].code"));
            assertThat((Boolean) JsonPath.read(json, "$.first")).isEqualTo(page == 0);
            assertThat((Boolean) JsonPath.read(json, "$.last")).isEqualTo(page == 3);
            assertThat((List<?>) JsonPath.read(json, "$.content")).hasSize(page == 3 ? 4 : 20);
        }
        assertThat(all).hasSize(64).doesNotHaveDuplicates();
    }

    @Test
    @DisplayName("Страница за пределами списка — пустой content, а не ошибка")
    void pageBeyondEnd() throws Exception {
        mvc.perform(objects("pageNumber", "4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(64))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    @DisplayName("pageSize 100 помещает все карточки на одну страницу, pageSize 1 даёт 64 страницы")
    void pageSizeBounds() throws Exception {
        assertThat(codes(objects("pageSize", "100"))).hasSize(64);
        assertThat((Integer) JsonPath.read(body(objects("pageSize", "1")), "$.totalPages")).isEqualTo(64);
    }

    @Test
    @DisplayName("Источник «Обращения клиентов»: 24 карточки на двух страницах, на второй четыре")
    void filterBySource() throws Exception {
        assertThat(total(objects("sourcesIds", "1"))).isEqualTo(24);
        assertThat(codes(objects("sourcesIds", "1", "pageNumber", "1"))).hasSize(4);
        assertThat(total(objects("sourcesIds", "1", "sourcesIds", "2"))).isEqualTo(34);
        assertThat(total(objects("sourcesIds", "1,2"))).isEqualTo(34);
    }

    @Test
    @DisplayName("Источник «Обращения клиентов» вместе с процессом «Подбор персонала» — пусто")
    void emptyCombination() throws Exception {
        mvc.perform(objects("sourcesIds", "1", "processesIds", "9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(0))
                .andExpect(jsonPath("$.metadata").doesNotExist());
        assertThat(total(objects("processesIds", "9"))).isEqualTo(4);
    }

    @Test
    @DisplayName("Код процесса и клиентский путь")
    void filterByProcessCodeAndJourney() throws Exception {
        assertThat(codes(objects("processCode", "PRC-09"))).hasSize(4);
        assertThat(total(objects("processCode", "PRC-99"))).isZero();
        assertThat(total(objects("cjIds", "6"))).isEqualTo(4);
        // два процесса клиентского пути «Получение кредита»: 8 + 6 карточек
        assertThat(total(objects("cjIds", "1"))).isEqualTo(14);
    }

    @ParameterizedTest(name = "фильтр {0}={1}")
    @CsvSource({
            "ownerIds,owner_id,3",
            "creatorIds,creator_id,5",
            "scenarioIds,scenario_id,4",
            "processesIds,process_id,8",
            "objectsIds,id,42"
    })
    @DisplayName("Фильтры по идентификаторам совпадают с отбором напрямую из таблицы")
    void idFiltersMatchTable(String param, String column, long value) throws Exception {
        List<String> expected = expectedCodes(row -> ((Number) row.get(column)).longValue() == value);
        assertThat(expected).isNotEmpty();
        assertThat(codes(objects(param, String.valueOf(value), "pageSize", "100")))
                .containsExactlyInAnyOrderElementsOf(expected);
    }

    @Test
    @DisplayName("Статусы: один, несколько; число карточек по статусам")
    void filterByStatuses() throws Exception {
        assertThat(total(objects("statuses", "NEW"))).isEqualTo(8);
        assertThat(total(objects("statuses", "NEW", "statuses", "REJECTED"))).isEqualTo(14);
        assertThat(total(objects("statuses", "NEW,REJECTED,IMPLEMENTED"))).isEqualTo(22);
    }

    @Test
    @DisplayName("Дата создания: границы включительно, весь последний день входит")
    void filterByDates() throws Exception {
        assertThat(codes(objects("createDateFrom", "2026-12-11"))).containsExactly("OBJ-1042");
        assertThat(codes(objects("createDateFrom", "2026-12-10"))).containsExactly("OBJ-1042", "OBJ-1010");
        // OBJ-1010 создана 10.12 в 18:56: при «по 10.12» она входит, OBJ-1042 (11.12) — нет
        assertThat(codes(objects("createDateTo", "2026-12-10"))).contains("OBJ-1010").doesNotContain("OBJ-1042");
        assertThat(codes(objects("createDateFrom", "2026-12-10", "createDateTo", "2026-12-10"))).containsExactly("OBJ-1010");
        assertThat(total(objects("createDateTo", "2026-08-31"))).isZero();

        LocalDate from = LocalDate.of(2026, 10, 1);
        LocalDate to = LocalDate.of(2026, 10, 31);
        List<String> expected = expectedCodes(row -> {
            LocalDate created = ((Timestamp) row.get("created_at")).toLocalDateTime().toLocalDate();
            return !created.isBefore(from) && !created.isAfter(to);
        });
        assertThat(codes(objects("createDateFrom", "2026-10-01", "createDateTo", "2026-10-31", "pageSize", "100")))
                .containsExactlyInAnyOrderElementsOf(expected);
    }

    @Test
    @DisplayName("Фильтры соединяются по «И»")
    void filtersCombineWithAnd() throws Exception {
        List<String> expected = expectedCodes(row -> ((Number) row.get("source_id")).longValue() == 4
                && ((Number) row.get("process_id")).longValue() == 5
                && row.get("status").equals("UNDER_REVIEW"));
        assertThat(expected).isNotEmpty();
        assertThat(codes(objects("sourcesIds", "4", "processesIds", "5", "statuses", "UNDER_REVIEW")))
                .containsExactlyInAnyOrderElementsOf(expected);
    }

    @Test
    @DisplayName("Сортировка по умолчанию — по дате создания, новые сверху")
    void defaultSortIsNewestFirst() throws Exception {
        List<String> byTable = allRows().stream()
                .sorted(Comparator.comparing((Map<String, Object> row) -> (Timestamp) row.get("created_at")).reversed())
                .map(row -> (String) row.get("code"))
                .toList();
        assertThat(codes(objects("pageSize", "100"))).containsExactlyElementsOf(byTable);
    }

    @Test
    @DisplayName("Сортировка по каждому полю совпадает с сортировкой таблицы")
    void sortByEveryField() throws Exception {
        assertThat(codes(objects("sortBy", "code", "sortDirection", "ASC", "pageSize", "100")))
                .containsExactlyElementsOf(sortedCodes(Comparator.comparing(row -> (String) row.get("code"))));
        assertThat(codes(objects("sortBy", "name", "sortDirection", "ASC", "pageSize", "100")))
                .containsExactlyElementsOf(sortedCodes(Comparator.comparing((Map<String, Object> row) -> (String) row.get("name"))
                        .thenComparing(row -> ((Number) row.get("id")).longValue())));
        assertThat(codes(objects("sortBy", "ratingTotal", "sortDirection", "DESC", "pageSize", "100")))
                .containsExactlyElementsOf(sortedCodes(Comparator.comparing((Map<String, Object> row) -> ((Number) row.get("rating_total")).intValue())
                        .thenComparing(row -> ((Number) row.get("id")).longValue()).reversed()));
        assertThat(codes(objects("sortBy", "status", "sortDirection", "ASC", "pageSize", "100")))
                .containsExactlyElementsOf(sortedCodes(Comparator.comparing((Map<String, Object> row) -> (String) row.get("status"))
                        .thenComparing(row -> ((Number) row.get("id")).longValue())));
    }

    @Test
    @DisplayName("При равных значениях порядок задаёт id, поэтому страницы не пересекаются")
    void equalValuesAreOrderedById() throws Exception {
        List<String> ascending = new ArrayList<>();
        for (int page = 0; page < 7; page++) {
            ascending.addAll(codes(objects("sortBy", "status", "sortDirection", "ASC", "pageSize", "10", "pageNumber", String.valueOf(page))));
        }
        assertThat(ascending).hasSize(64).doesNotHaveDuplicates();
        assertThat(ascending).containsExactlyElementsOf(sortedCodes(Comparator.comparing((Map<String, Object> row) -> (String) row.get("status"))
                .thenComparing(row -> ((Number) row.get("id")).longValue())));

        List<String> descending = codes(objects("sortBy", "status", "sortDirection", "DESC", "pageSize", "100"));
        List<String> reversed = new ArrayList<>(ascending);
        Collections.reverse(reversed);
        assertThat(descending).containsExactlyElementsOf(reversed);
    }

    @ParameterizedTest(name = "{0}={1} — ошибка 400")
    @CsvSource({
            "sortBy,foo",
            "sortBy,CREATEDAT",
            "sortBy,",
            "sortDirection,up",
            "sortDirection,",
            "statuses,UNKNOWN",
            "pageSize,0",
            "pageSize,101",
            "pageSize,abc",
            "pageNumber,-1",
            "pageNumber,x",
            "sourcesIds,abc",
            "createDateFrom,2026-13-45",
            "createDateTo,вчера"
    })
    @DisplayName("Неверный параметр — 400 и понятное сообщение в metadata.message")
    void invalidParameters(String param, String value) throws Exception {
        mvc.perform(objects(param, value == null ? "" : value))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.metadata.message").value(org.hamcrest.Matchers.startsWith("Параметр " + param)));
    }

    private List<String> expectedCodes(Predicate<Map<String, Object>> condition) {
        return allRows().stream().filter(condition).map(row -> (String) row.get("code")).toList();
    }

    private List<String> sortedCodes(Comparator<Map<String, Object>> comparator) {
        return allRows().stream().sorted(comparator).map(row -> (String) row.get("code")).toList();
    }
}
