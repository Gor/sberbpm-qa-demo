package ru.demo.sberbpm.object;

import com.jayway.jsonpath.JsonPath;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

/**
 * Основа интеграционных тестов: настоящий Spring, встроенный PostgreSQL на свободном порту (app.db.port=0),
 * поэтому тесты идут при запущенном сервере. Контекст и база создаются один раз на все тесты.
 */
@SpringBootTest(properties = {
        "app.db.port=0",
        "spring.jpa.properties.hibernate.generate_statistics=true"
})
@AutoConfigureMockMvc(print = MockMvcPrint.NONE)
abstract class AbstractApiTest {

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected JdbcTemplate jdbc;

    /** GET /v1/object с параметрами «имя, значение, имя, значение…». */
    protected MockHttpServletRequestBuilder objects(String... params) {
        MockHttpServletRequestBuilder request = MockMvcRequestBuilders.get("/v1/object");
        for (int i = 0; i < params.length; i += 2) {
            request.param(params[i], params[i + 1]);
        }
        return request;
    }

    protected String body(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request).andReturn().getResponse().getContentAsString();
    }

    protected int statusOf(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request).andReturn().getResponse().getStatus();
    }

    /** Коды карточек из ответа списка, в порядке выдачи. */
    protected List<String> codes(MockHttpServletRequestBuilder request) throws Exception {
        return JsonPath.read(body(request), "$.content[*].code");
    }

    protected int total(MockHttpServletRequestBuilder request) throws Exception {
        return JsonPath.read(body(request), "$.totalElements");
    }

    /** Строки таблицы object, прочитанные напрямую из базы: независимый от кода сервера источник истины. */
    protected List<Map<String, Object>> allRows() {
        return jdbc.queryForList("""
                SELECT o.id, o.code, o.name, o.status, o.rating_total, o.created_at, o.source_id, o.creator_id, o.owner_id,
                       o.process_id, p.code AS process_code, p.customer_journey_id, o.scenario_id,
                       o.problem, o.root_cause, o.solution, o.effect
                FROM object o JOIN process p ON p.id = o.process_id
                ORDER BY o.id""");
    }
}
