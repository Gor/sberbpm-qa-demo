package ru.demo.sberbpm.object;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.jayway.jsonpath.JsonPath;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Данные, на которых строится показ: если их испортить, тест скажет, какой набор сломан. */
class TestDataTest extends AbstractApiTest {

    private static final Pattern STANDALONE_SOGL = Pattern.compile("(?<![\\p{L}])согл(?![\\p{L}])", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    @Test
    @DisplayName("64 карточки с кодами OBJ-1001…OBJ-1064, даты с 1 сентября по 11 декабря 2026, новейшая — OBJ-1042")
    void cardsAndDates() throws Exception {
        List<Map<String, Object>> rows = allRows();
        assertThat(rows).hasSize(64);
        assertThat(rows.stream().map(row -> (String) row.get("code")).toList())
                .containsExactlyElementsOf(IntStream.rangeClosed(1001, 1064).mapToObj(n -> "OBJ-" + n).toList());

        List<LocalDateTime> dates = rows.stream().map(row -> ((Timestamp) row.get("created_at")).toLocalDateTime()).toList();
        assertThat(dates).allSatisfy(date -> assertThat(date).isBetween(
                LocalDateTime.of(2026, 9, 1, 0, 0), LocalDateTime.of(2026, 12, 11, 23, 59, 59)));
        assertThat(dates).doesNotHaveDuplicates();
        assertThat(codes(objects())).first().isEqualTo("OBJ-1042");
    }

    @Test
    @DisplayName("Справочники: сотрудников 12–15, процессов 8–10, клиентских путей 5–6, источников 5, статусов 5–6")
    void referenceSizes() throws Exception {
        assertThat(jdbc.queryForObject("SELECT count(*) FROM employee", Integer.class)).isBetween(12, 15);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM process", Integer.class)).isBetween(8, 10);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM customer_journey", Integer.class)).isBetween(5, 6);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM source", Integer.class)).isEqualTo(5);
        assertThat(jdbc.queryForObject("SELECT count(DISTINCT status) FROM object", Integer.class)).isBetween(5, 6);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM process WHERE customer_journey_id IS NULL", Integer.class)).isZero();
    }

    @Test
    @DisplayName("Набор 1: OBJ-1042 «Согласование договора» в статусе «В работе»")
    void card1042() {
        Map<String, Object> row = row("OBJ-1042");
        assertThat(row.get("name")).isEqualTo("Согласование договора");
        assertThat(row.get("status")).isEqualTo("IN_PROGRESS");
    }

    @Test
    @DisplayName("Набор 2: OBJ-1006 содержит «согласовать» и ни одной формы «согласование»")
    void verbWithoutNoun() {
        List<String> found = allRows().stream()
                .filter(row -> text(row).contains("согласовать") && !text(row).contains("согласовани"))
                .map(row -> (String) row.get("code")).toList();
        assertThat(found).containsExactly("OBJ-1006");
    }

    @Test
    @DisplayName("Набор 3: в OBJ-1058 «согласования» только в эффекте, по «согл» она не находится")
    void soglOnlyInEffect() throws Exception {
        Map<String, Object> row = row("OBJ-1058");
        assertThat(((String) row.get("effect")).toLowerCase(Locale.ROOT)).contains("согласования");
        assertThat(searchedText(row)).doesNotContain("согл");
        assertThat(codes(objects("name", "согл"))).doesNotContain("OBJ-1058");
    }

    @Test
    @DisplayName("Набор 4: в OBJ-1014 «договор» только в корневых причинах, «аномалия» только в решении; ещё три карточки с аномалиями")
    void contractAndAnomalyInDifferentFields() {
        Map<String, Object> row = row("OBJ-1014");
        assertThat(fieldsWith(row, "договор")).containsExactly("root_cause");
        assertThat(fieldsWith(row, "аномалия")).containsExactly("solution");

        List<String> anomalyCards = allRows().stream()
                .filter(r -> text(r).contains("аномали"))
                .map(r -> (String) r.get("code")).toList();
        assertThat(anomalyCards).containsExactlyInAnyOrder("OBJ-1014", "OBJ-1031", "OBJ-1043", "OBJ-1050");
        assertThat(text(row("OBJ-1043"))).contains("аномалии");
        assertThat(text(row("OBJ-1050"))).contains("аномалию");
    }

    @Test
    @DisplayName("Набор 5: «клиент» в любой форме находит больше 20 карточек")
    void wordClient() throws Exception {
        assertThat(total(objects("name", "клиент"))).isEqualTo(36).isGreaterThan(20);
    }

    @Test
    @DisplayName("Набор 6: «Обращения клиентов» — ровно 24 карточки, ни одной с процессом «Подбор персонала»")
    void sourceClientRequests() throws Exception {
        assertThat(total(objects("sourcesIds", "1"))).isEqualTo(24);
        assertThat(total(objects("sourcesIds", "1", "processesIds", "9"))).isZero();

        assertThat(jdbc.queryForObject("SELECT name FROM source WHERE id = 1", String.class)).isEqualTo("Обращения клиентов");
        assertThat(jdbc.queryForObject("SELECT name FROM process WHERE id = 9", String.class)).isEqualTo("Подбор персонала");
        long hiringWithOtherSources = allRows().stream()
                .filter(row -> ((Number) row.get("process_id")).longValue() == 9)
                .filter(row -> ((Number) row.get("source_id")).longValue() != 1)
                .count();
        assertThat(hiringWithOtherSources).isGreaterThanOrEqualTo(3);
    }

    @Test
    @DisplayName("Набор 7: отдельного слова «согл» нет нигде, а подстрока «согл» находит от 4 до 8 карточек")
    void soglIsNeverAWord() throws Exception {
        assertThat(allRows()).noneSatisfy(row -> assertThat(STANDALONE_SOGL.matcher(text(row)).find()).isTrue());
        assertThat(total(objects("name", "согл"))).isBetween(4, 8);
    }

    @Test
    @DisplayName("Тексты: каждое из четырёх полей — от одного до трёх предложений; в данных нет настоящих названий и % вне OBJ-1055")
    void textQuality() {
        Pattern sentenceEnd = Pattern.compile("(?<=[.!?])\\s+");
        for (Map<String, Object> row : allRows()) {
            for (String field : List.of("problem", "root_cause", "solution", "effect")) {
                String value = (String) row.get(field);
                assertThat(sentenceEnd.split(value.strip()).length)
                        .as("%s, поле %s: %s", row.get("code"), field, value).isBetween(1, 3);
                assertThat(value).endsWith(".");
            }
            assertThat(text(row)).as((String) row.get("code")).doesNotContain("сбер");
            assertThat(searchedText(row).contains("%") && !"OBJ-1055".equals(row.get("code")))
                    .as("знак % в искомых полях %s", row.get("code")).isFalse();
        }
    }

    @Test
    @DisplayName("Каждая карточка выдаётся списком и полной карточкой без пустых полей")
    void everyCardIsComplete() throws Exception {
        for (int id = 1; id <= 64; id++) {
            String json = body(get("/v1/object/" + id));
            for (String path : List.of("$.name", "$.problem", "$.rootCause", "$.solution", "$.effect", "$.source.name",
                    "$.creatorEmployee.fullName", "$.ownerEmployee.fullName", "$.process.code", "$.customerJourney.name", "$.scenario.name")) {
                assertThat(JsonPath.<String>read(json, path)).as("карточка %d, %s", id, path).isNotBlank();
            }
        }
    }

    private Map<String, Object> row(String code) {
        return allRows().stream().filter(row -> row.get("code").equals(code)).findFirst().orElseThrow();
    }

    private static String searchedText(Map<String, Object> row) {
        return String.join(" ", (String) row.get("name"), (String) row.get("problem"),
                (String) row.get("root_cause"), (String) row.get("solution")).toLowerCase(Locale.ROOT);
    }

    private static String text(Map<String, Object> row) {
        return searchedText(row) + " " + ((String) row.get("effect")).toLowerCase(Locale.ROOT);
    }

    private static List<String> fieldsWith(Map<String, Object> row, String part) {
        return List.of("name", "problem", "root_cause", "solution", "effect").stream()
                .filter(field -> ((String) row.get(field)).toLowerCase(Locale.ROOT).contains(part))
                .toList();
    }
}
