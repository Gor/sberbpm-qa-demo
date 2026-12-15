package ru.demo.sberbpm.object.exception;

public class ObjectNotFoundException extends RuntimeException {

    public ObjectNotFoundException(Long id) {
        super("Объект с идентификатором " + id + " не найден");
    }
}
