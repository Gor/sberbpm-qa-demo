package ru.demo.sberbpm.object;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Поиск по параметру name в его текущем виде: подстрока без учёта регистра в четырёх полях. */
class ObjectSearchTest extends AbstractApiTest {

    private static final List<String> SOGL_CARDS =
            List.of("OBJ-1002", "OBJ-1006", "OBJ-1033", "OBJ-1034", "OBJ-1042", "OBJ-1062");

    @Test
    @DisplayName("«согл» находит часть слова: «Согласование договора» и ещё пять карточек")
    void partOfWordIsFound() throws Exception {
        assertThat(codes(objects("name", "согл"))).containsExactlyInAnyOrderElementsOf(SOGL_CARDS);
        assertThat(codes(objects("name", "согл"))).first().isEqualTo("OBJ-1042");
    }

    @Test
    @DisplayName("Регистр не важен: «СОГЛ», «Согл», «согл» дают один результат")
    void caseInsensitive() throws Exception {
        assertThat(codes(objects("name", "СОГЛ"))).containsExactlyInAnyOrderElementsOf(SOGL_CARDS);
        assertThat(codes(objects("name", "Согл"))).containsExactlyInAnyOrderElementsOf(SOGL_CARDS);
    }

    @Test
    @DisplayName("Ищет в проблеме, корневых причинах и решении, а не только в названии")
    void searchesAllFourFields() throws Exception {
        // OBJ-1002: в корневых причинах; OBJ-1006 и OBJ-1034: в проблеме; OBJ-1062: в решении; OBJ-1042: в названии
        assertThat(codes(objects("name", "без согласования текста"))).containsExactly("OBJ-1002");
        assertThat(codes(objects("name", "согласовать письмами"))).containsExactly("OBJ-1006");
        assertThat(codes(objects("name", "согласование отступлений"))).containsExactly("OBJ-1034");
        assertThat(codes(objects("name", "на согласование старшему"))).containsExactly("OBJ-1062");
        assertThat(codes(objects("name", "согласование договора"))).containsExactly("OBJ-1042");
    }

    @Test
    @DisplayName("По коду объекта не ищет")
    void codeIsNotSearched() throws Exception {
        assertThat(total(objects("name", "OBJ-1042"))).isZero();
        assertThat(total(objects("name", "obj"))).isZero();
        assertThat(total(objects("name", "1042"))).isZero();
    }

    @Test
    @DisplayName("По эффекту не ищет: фраза есть только в effect карточки OBJ-1058")
    void effectIsNotSearched() throws Exception {
        String effect = JsonPath.read(body(get("/v1/object/58")), "$.effect");
        assertThat(effect).contains("согласования заявки");

        assertThat(total(objects("name", "согласования заявки"))).isZero();
        assertThat(codes(objects("name", "согл"))).doesNotContain("OBJ-1058");
    }

    @Test
    @DisplayName("Символ % ищется буквально, а не как «любая строка»")
    void percentIsLiteral() throws Exception {
        assertThat(codes(objects("name", "%"))).containsExactly("OBJ-1055");
        assertThat(codes(objects("name", "27%"))).containsExactly("OBJ-1055");
        assertThat(total(objects("name", "со%л"))).isZero();
    }

    @Test
    @DisplayName("Символы _ и \\ тоже ищутся буквально")
    void underscoreAndBackslashAreLiteral() throws Exception {
        assertThat(total(objects("name", "_"))).isZero();
        assertThat(total(objects("name", "с_г"))).isZero();
        assertThat(total(objects("name", "\\"))).isZero();
        assertThat(total(objects("name", "сог\\"))).isZero();
    }

    @Test
    @DisplayName("Запрос из двух слов — одна подстрока, а не два слова")
    void twoWordsAreOneSubstring() throws Exception {
        assertThat(codes(objects("name", "согласование договора"))).containsExactly("OBJ-1042");
        // слова в обратном порядке одной подстроки не образуют
        assertThat(total(objects("name", "договора согласование"))).isZero();
        // оба слова есть в карточке, но не подряд
        assertThat(total(objects("name", "согласование клиент"))).isZero();
    }

    @Test
    @DisplayName("Один символ ищется как обычный запрос")
    void singleCharacter() throws Exception {
        long expected = allRows().stream().filter(row -> containsInSearchedFields(row, "й")).count();
        assertThat(expected).isGreaterThan(0);
        assertThat(total(objects("name", "й"))).isEqualTo((int) expected);
        assertThat(total(objects("name", "Й"))).isEqualTo((int) expected);
    }

    @Test
    @DisplayName("Длина name: 100 символов можно, 101 — ответ 400 с сообщением")
    void maxLength() throws Exception {
        assertThat(statusOf(objects("name", "а".repeat(100)))).isEqualTo(200);

        mvc.perform(objects("name", "а".repeat(101)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.metadata.message").value("Параметр name: длина не должна превышать 100 символов"));
    }

    @Test
    @DisplayName("Набор символов не проверяется: скобки, кавычки, SQL-символы и эмодзи — обычный запрос")
    void anyCharactersAreAllowed() throws Exception {
        for (String text : List.of("'; DROP TABLE object; --", "<script>", "a\"b", "😀", "((", "[а-я]", ".*")) {
            mvc.perform(objects("name", text))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.totalElements").value(0));
        }
        assertThat(total(objects("name", "object"))).isZero();
    }

    @Test
    @DisplayName("Пустой, из пробелов или отсутствующий name — без поиска, видны все 64 карточки")
    void blankMeansNoSearch() throws Exception {
        assertThat(total(objects())).isEqualTo(64);
        assertThat(total(objects("name", ""))).isEqualTo(64);
        assertThat(total(objects("name", "   "))).isEqualTo(64);
        assertThat(total(objects("name", "\t "))).isEqualTo(64);
    }

    @Test
    @DisplayName("Пробелы по краям запроса не учитываются")
    void surroundingSpacesAreIgnored() throws Exception {
        assertThat(codes(objects("name", "  согл  "))).containsExactlyInAnyOrderElementsOf(SOGL_CARDS);
    }

    @Test
    @DisplayName("Поиск работает вместе с фильтрами по «И»")
    void searchWithFilters() throws Exception {
        assertThat(codes(objects("name", "согл", "sourcesIds", "2"))).containsExactlyInAnyOrder("OBJ-1033", "OBJ-1042");
        assertThat(codes(objects("name", "согл", "processesIds", "8"))).containsExactlyInAnyOrder("OBJ-1006", "OBJ-1034", "OBJ-1042");
        assertThat(codes(objects("name", "согл", "statuses", "IN_PROGRESS")))
                .containsExactlyInAnyOrder("OBJ-1033", "OBJ-1034", "OBJ-1042");
        // три фильтра вместе: сужают до единственной карточки
        assertThat(codes(objects("name", "согл", "sourcesIds", "2", "statuses", "IN_PROGRESS", "processesIds", "8")))
                .containsExactly("OBJ-1042");
        // поиск находит карточки, но фильтр их исключает
        assertThat(total(objects("name", "согл", "sourcesIds", "1"))).isZero();
    }

    @Test
    @DisplayName("Поиск и страницы: totalElements считается по найденному, а не по всем карточкам")
    void searchWithPaging() throws Exception {
        String page = body(objects("name", "клиент", "pageSize", "10", "pageNumber", "3"));
        assertThat((Integer) JsonPath.read(page, "$.totalElements")).isEqualTo(36);
        assertThat((Integer) JsonPath.read(page, "$.totalPages")).isEqualTo(4);
        assertThat(codes(objects("name", "клиент", "pageSize", "10", "pageNumber", "3"))).hasSize(6);
    }

    private static boolean containsInSearchedFields(Map<String, Object> row, String text) {
        return List.of("name", "problem", "root_cause", "solution").stream()
                .anyMatch(field -> ((String) row.get(field)).toLowerCase(Locale.ROOT).contains(text.toLowerCase(Locale.ROOT)));
    }
}
