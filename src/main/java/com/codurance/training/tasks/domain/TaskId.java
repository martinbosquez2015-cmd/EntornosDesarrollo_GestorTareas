package com.codurance.training.tasks.domain;

import java.util.Objects;
/*
* Encapsula el identificador de tarea. soporta los IDs numéricos
* y valida que no estén vacíos ni contengan espacios o caracteres no alfanuméricos,
* dando paso al bloque de IDs personalizables.
* */
public final class TaskId {
    private static final String VALID_ID_PATTERN = "[A-Za-z0-9]+";

    private final String value;

    private TaskId(String value) {
        if (value == null || !value.matches(VALID_ID_PATTERN)) {
            throw new IllegalArgumentException("TaskId must be alphanumeric without spaces or special characters");
        }
        this.value = value;
    }

    public static TaskId from(String rawValue) {
        if (rawValue == null) {
            throw new IllegalArgumentException("TaskId cannot be null");
        }
        return new TaskId(rawValue.trim());
    }

    public static TaskId sequential(long number) {
        if (number <= 0) {
            throw new IllegalArgumentException("Sequential TaskId must be positive");
        }
        return new TaskId(Long.toString(number));
    }

    public void writeTo(TaskIdConsumer consumer) {
        Objects.requireNonNull(consumer).accept(value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TaskId)) {
            return false;
        }
        TaskId taskId = (TaskId) o;
        return value.equals(taskId.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }

    @FunctionalInterface
    public interface TaskIdConsumer {
        void accept(String idValue);
    }
}