package ru.demo.sberbpm.object;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.demo.sberbpm.object.controller.ObjectController;
import ru.demo.sberbpm.object.dto.ObjectFilter;
import ru.demo.sberbpm.object.exception.ApiExceptionHandler;
import ru.demo.sberbpm.object.service.ObjectService;
import org.springframework.context.annotation.Import;

/** Ответ 500: тот же формат, что и у остальных ошибок, без подробностей внутренней ошибки. */
// Лог выключен: ошибка в тесте намеренная, её стек в выводе похож на настоящее падение
@WebMvcTest(controllers = ObjectController.class, properties = "logging.level.ru.demo.sberbpm=OFF")
@Import(ApiExceptionHandler.class)
class ErrorHandlingTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ObjectService service;

    @Test
    @DisplayName("Сбой в сервисе — 500, пустой content и русское сообщение в metadata.message")
    void internalError() throws Exception {
        when(service.search(any(ObjectFilter.class))).thenThrow(new IllegalStateException("подробности сбоя"));

        mvc.perform(get("/v1/object"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.metadata.message").value("Внутренняя ошибка сервера. Повторите запрос позже"));
    }
}
