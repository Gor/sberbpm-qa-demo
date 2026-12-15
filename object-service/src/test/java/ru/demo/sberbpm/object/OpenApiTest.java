package ru.demo.sberbpm.object;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Описание API и Swagger UI. */
class OpenApiTest extends AbstractApiTest {

    private static final String NAME_DESCRIPTION =
            "Поиск по подстроке в полях: название, проблема/наблюдение, корневые причины, предложение/решение";

    @Test
    @DisplayName("GET /v1/object описывает только ответ 200, ответы 400 и 500 из обработчика ошибок не попадают")
    void listDescribesOnlyOk() throws Exception {
        Map<String, Object> responses = JsonPath.read(body(get("/v3/api-docs")), "$.paths['/v1/object'].get.responses");
        assertThat(responses.keySet()).containsExactly("200");
    }

    @Test
    @DisplayName("Остальные методы тоже описывают только 200")
    void everyEndpointDescribesOnlyOk() throws Exception {
        Map<String, Map<String, Object>> paths = JsonPath.read(body(get("/v3/api-docs")), "$.paths");
        assertThat(paths.keySet()).contains("/v1/object", "/v1/object/{id}", "/v1/source", "/v1/process",
                "/v1/customer-journey", "/v1/employee", "/v1/scenario", "/v1/status");
        paths.forEach((path, methods) -> {
            Map<String, Object> get = JsonPath.read(methods, "$.get");
            assertThat(JsonPath.<Map<String, Object>>read(get, "$.responses").keySet())
                    .as("ответы %s", path).containsExactly("200");
        });
    }

    @Test
    @DisplayName("Параметр name: русское описание и maxLength 100")
    void nameParameter() throws Exception {
        String api = body(get("/v3/api-docs"));
        List<String> descriptions = JsonPath.read(api, "$.paths['/v1/object'].get.parameters[?(@.name=='name')].description");
        List<Integer> maxLengths = JsonPath.read(api, "$.paths['/v1/object'].get.parameters[?(@.name=='name')].schema.maxLength");
        assertThat(descriptions).containsExactly(NAME_DESCRIPTION);
        assertThat(maxLengths).containsExactly(100);
    }

    @Test
    @DisplayName("Все параметры списка описаны, значения по умолчанию и границы заданы")
    void listParameters() throws Exception {
        String api = body(get("/v3/api-docs"));
        List<String> names = JsonPath.read(api, "$.paths['/v1/object'].get.parameters[*].name");
        assertThat(names).containsExactlyInAnyOrder("name", "objectsIds", "sourcesIds", "processesIds", "processCode",
                "cjIds", "ownerIds", "creatorIds", "scenarioIds", "statuses", "createDateFrom", "createDateTo",
                "pageNumber", "pageSize", "sortBy", "sortDirection");
        String param = "$.paths['/v1/object'].get.parameters[?(@.name=='%s')].schema.%s";
        assertThat(JsonPath.<List<Object>>read(api, param.formatted("pageSize", "default"))).containsExactly(20);
        assertThat(JsonPath.<List<Object>>read(api, param.formatted("pageSize", "minimum"))).containsExactly(1);
        assertThat(JsonPath.<List<Object>>read(api, param.formatted("pageSize", "maximum"))).containsExactly(100);
        assertThat(JsonPath.<List<Object>>read(api, param.formatted("pageNumber", "default"))).containsExactly(0);
        assertThat(JsonPath.<List<Object>>read(api, param.formatted("sortBy", "default"))).containsExactly("createdAt");
        assertThat(JsonPath.<List<Object>>read(api, param.formatted("sortDirection", "default"))).containsExactly("DESC");
        assertThat(JsonPath.<List<List<String>>>read(api, param.formatted("sortBy", "enum")).get(0))
                .containsExactly("createdAt", "code", "name", "status", "ratingTotal");
    }

    @Test
    @DisplayName("У параметров списка нет примеров и обязательных: Swagger подставил бы примеры в запрос как фильтры")
    void listParametersDoNotPrefillFilters() throws Exception {
        String api = body(get("/v3/api-docs"));
        String params = "$.paths['/v1/object'].get.parameters";
        assertThat(JsonPath.<List<Object>>read(api, params + "[*].example")).isEmpty();
        assertThat(JsonPath.<List<Object>>read(api, params + "[*].schema.example")).isEmpty();
        assertThat(JsonPath.<List<Object>>read(api, params + "[?(@.required==true)]")).isEmpty();
    }

    @Test
    @DisplayName("Схема ответа называется ObjectPageResponseObjectCard и содержит поля страницы")
    void responseSchema() throws Exception {
        String api = body(get("/v3/api-docs"));
        assertThat(JsonPath.<String>read(api, "$.paths['/v1/object'].get.responses['200'].content['application/json'].schema['$ref']"))
                .isEqualTo("#/components/schemas/ObjectPageResponseObjectCard");
        Map<String, Object> properties = JsonPath.read(api, "$.components.schemas.ObjectPageResponseObjectCard.properties");
        assertThat(properties.keySet()).containsExactlyInAnyOrder("content", "totalElements", "totalPages", "first", "last", "metadata");
        Map<String, Object> card = JsonPath.read(api, "$.components.schemas.ObjectCard.properties");
        assertThat(card.keySet()).contains("id", "code", "name", "status", "statusDescription", "ratingTotal", "ratingMy",
                "createdAt", "source", "creatorEmployee", "ownerEmployee", "process", "customerJourney");
    }

    @Test
    @DisplayName("Заголовок документации — object-service")
    void title() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("object-service"));
    }

    @Test
    @DisplayName("Swagger UI открывается и по /swagger-ui, и по /swagger-ui/index.html; «Try it out» включён")
    void swaggerUi() throws Exception {
        mvc.perform(get("/swagger-ui"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", "/swagger-ui/index.html"));
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs/swagger-config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tryItOutEnabled").value(true));
    }
}
