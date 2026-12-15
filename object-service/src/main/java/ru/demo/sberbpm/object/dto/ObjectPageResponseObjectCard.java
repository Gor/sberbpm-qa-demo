package ru.demo.sberbpm.object.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Page;

/** Страница объектов. При ошибке content пуст, а текст ошибки лежит в metadata.message. */
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Страница объектов")
public class ObjectPageResponseObjectCard {

    @Schema(description = "Карточки на странице")
    private List<ObjectCard> content;

    @Schema(description = "Всего объектов, подходящих под фильтры")
    private long totalElements;

    @Schema(description = "Всего страниц")
    private int totalPages;

    @Schema(description = "Это первая страница")
    private boolean first;

    @Schema(description = "Это последняя страница")
    private boolean last;

    @Schema(description = "Сообщение об ошибке; в успешном ответе не выводится")
    private Metadata metadata;

    public static ObjectPageResponseObjectCard of(Page<ObjectCard> page) {
        ObjectPageResponseObjectCard response = new ObjectPageResponseObjectCard();
        response.content = page.getContent();
        response.totalElements = page.getTotalElements();
        response.totalPages = page.getTotalPages();
        response.first = page.isFirst();
        response.last = page.isLast();
        return response;
    }

    public static ObjectPageResponseObjectCard error(String message) {
        ObjectPageResponseObjectCard response = new ObjectPageResponseObjectCard();
        response.content = List.of();
        response.first = true;
        response.last = true;
        response.metadata = new Metadata(message);
        return response;
    }
}
