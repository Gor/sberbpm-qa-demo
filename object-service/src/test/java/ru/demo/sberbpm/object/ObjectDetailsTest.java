package ru.demo.sberbpm.object;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.hibernate.SessionFactory;
import jakarta.persistence.EntityManagerFactory;

/** Карточка объекта, справочники и обращения к базе. */
class ObjectDetailsTest extends AbstractApiTest {

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    @DisplayName("Полная карточка OBJ-1042: поля списка и проблема, причины, решение, эффект, сценарий")
    void fullCard() throws Exception {
        mvc.perform(get("/v1/object/42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.code").value("OBJ-1042"))
                .andExpect(jsonPath("$.name").value("Согласование договора"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.statusDescription").value("В работе"))
                .andExpect(jsonPath("$.createdAt").value("2026-12-11T14:35:00"))
                .andExpect(jsonPath("$.source.name").value("Опрос сотрудников"))
                .andExpect(jsonPath("$.process.code").value("PRC-08"))
                .andExpect(jsonPath("$.process.name").value("Подготовка и заключение договоров"))
                .andExpect(jsonPath("$.customerJourney.name").value("Бизнес-клиент и договоры"))
                .andExpect(jsonPath("$.creatorEmployee.fullName").isNotEmpty())
                .andExpect(jsonPath("$.ownerEmployee.fullName").isNotEmpty())
                .andExpect(jsonPath("$.problem").isNotEmpty())
                .andExpect(jsonPath("$.rootCause").isNotEmpty())
                .andExpect(jsonPath("$.solution").isNotEmpty())
                .andExpect(jsonPath("$.effect").isNotEmpty())
                .andExpect(jsonPath("$.scenario.name").value("Сокращение сроков"))
                .andExpect(jsonPath("$.metadata").doesNotExist());
    }

    @Test
    @DisplayName("Карточка, которой нет, — 404 с сообщением")
    void notFound() throws Exception {
        mvc.perform(get("/v1/object/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.metadata.message").value("Объект с идентификатором 999 не найден"));
        mvc.perform(get("/v1/object/0")).andExpect(status().isNotFound());
        mvc.perform(get("/v1/object/65")).andExpect(status().isNotFound());
        mvc.perform(get("/v1/object/abc")).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Справочники: источники, процессы, клиентские пути, сотрудники, сценарии, статусы")
    void references() throws Exception {
        assertThat((List<?>) JsonPath.read(body(get("/v1/source")), "$")).hasSize(5);
        assertThat((List<?>) JsonPath.read(body(get("/v1/process")), "$")).hasSize(9);
        assertThat((List<?>) JsonPath.read(body(get("/v1/customer-journey")), "$")).hasSize(6);
        assertThat((List<?>) JsonPath.read(body(get("/v1/employee")), "$")).hasSize(14);
        assertThat((List<?>) JsonPath.read(body(get("/v1/scenario")), "$")).hasSize(6);

        mvc.perform(get("/v1/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(6))
                .andExpect(jsonPath("$[?(@.code=='IN_PROGRESS')].description").value("В работе"))
                .andExpect(jsonPath("$[?(@.code=='NEW')].description").value("Новый"));
        mvc.perform(get("/v1/process"))
                .andExpect(jsonPath("$[?(@.name=='Подбор персонала')].code").value("PRC-09"));
    }

    @Test
    @DisplayName("Справочники отсортированы: источники по названию, процессы по коду")
    void referencesAreSorted() throws Exception {
        List<String> sources = JsonPath.read(body(get("/v1/source")), "$[*].name");
        assertThat(sources).isSorted();
        List<String> processCodes = JsonPath.read(body(get("/v1/process")), "$[*].code");
        assertThat(processCodes).isSorted();
    }

    @Test
    @DisplayName("Список не порождает запрос на каждую карточку: не больше двух запросов в базу")
    void listHasNoNPlusOne() throws Exception {
        var statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();

        statistics.clear();
        assertThat(codes(objects("pageSize", "100"))).hasSize(64);
        // один запрос за страницей и один за общим числом
        assertThat(statistics.getPrepareStatementCount()).isLessThanOrEqualTo(2);

        statistics.clear();
        mvc.perform(get("/v1/object/42")).andExpect(status().isOk());
        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
    }
}
