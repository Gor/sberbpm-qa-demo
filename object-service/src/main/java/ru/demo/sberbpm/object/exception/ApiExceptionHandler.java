package ru.demo.sberbpm.object.exception;

import java.util.Arrays;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.demo.sberbpm.object.dto.ObjectPageResponseObjectCard;

/**
 * Все ошибки возвращаются тем же телом, что и страница объектов: content пуст, текст — в metadata.message.
 * В OpenAPI эти ответы не попадают: springdoc.override-with-generic-response=false.
 */
@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ObjectPageResponseObjectCard> handleBadParameters(BindException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> describe(e, error))
                .collect(Collectors.joining("; "));
        return response(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(TypeMismatchException.class)
    public ResponseEntity<ObjectPageResponseObjectCard> handleTypeMismatch(TypeMismatchException e) {
        return response(HttpStatus.BAD_REQUEST,
                "Параметр " + e.getPropertyName() + ": недопустимое значение «" + e.getValue() + "»");
    }

    @ExceptionHandler(ObjectNotFoundException.class)
    public ResponseEntity<ObjectPageResponseObjectCard> handleNotFound(ObjectNotFoundException e) {
        return response(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ObjectPageResponseObjectCard> handleOther(Exception e) {
        // Ошибки самого Spring (неверный путь, метод) сохраняют свой код ответа
        if (e instanceof ErrorResponse spring && spring.getStatusCode().is4xxClientError()) {
            return response(spring.getStatusCode(), clientErrorMessage(spring.getStatusCode()));
        }
        log.error("Необработанная ошибка", e);
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "Внутренняя ошибка сервера. Повторите запрос позже");
    }

    private String describe(BindException e, FieldError error) {
        if (!error.isBindingFailure()) {
            return "Параметр " + error.getField() + ": " + error.getDefaultMessage();
        }
        String message = "Параметр " + error.getField() + ": недопустимое значение «" + error.getRejectedValue() + "»";
        Class<?> type = e.getBindingResult().getFieldType(error.getField());
        if (type != null && type.isEnum()) {
            String allowed = Arrays.stream(type.getEnumConstants()).map(Object::toString).collect(Collectors.joining(", "));
            message += ". Допустимые значения: " + allowed;
        }
        return message;
    }

    private String clientErrorMessage(HttpStatusCode status) {
        return switch (status.value()) {
            case 404 -> "Ресурс не найден";
            case 405 -> "Метод запроса не поддерживается";
            default -> "Некорректный запрос";
        };
    }

    private ResponseEntity<ObjectPageResponseObjectCard> response(HttpStatusCode status, String message) {
        return ResponseEntity.status(status).body(ObjectPageResponseObjectCard.error(message));
    }
}
