package com.codurance.training.tasks.domain;
/*
* Se encapsula la descripción de la tarea y se evitan cadenas nulas o vacías dentro del dominio
* */
import java.util.Objects;

public final class TaskDescription {
    private final String value;

    private TaskDescription(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("TaskDescription cannot be blank");
        }
        this.value = value;
    }

    public static TaskDescription from(String rawValue) {
        return new TaskDescription(rawValue);
    }

    public void writeTo(TaskDescriptionConsumer consumer) {
        Objects.requireNonNull(consumer).accept(value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TaskDescription)) {
            return false;
        }
        TaskDescription that = (TaskDescription) o;
        return value.equals(that.value);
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
    public interface TaskDescriptionConsumer {
        void accept(String description);
    }
}