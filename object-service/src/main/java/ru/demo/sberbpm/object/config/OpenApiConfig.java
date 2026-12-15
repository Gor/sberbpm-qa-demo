package ru.demo.sberbpm.object.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI().info(new Info()
                .title("object-service")
                .version("1.0.0")
                .description("Реестр объектов SberBPM: предложения по улучшению процессов. "
                        + "Список с фильтрами и поиском, карточка объекта и справочники для фильтров."));
    }
}
