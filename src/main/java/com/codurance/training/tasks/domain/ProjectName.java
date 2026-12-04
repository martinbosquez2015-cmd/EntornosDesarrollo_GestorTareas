package com.codurance.training.tasks.domain;
/*
* Se evita qe el nombre del proyecto sea un string suelto en todo el codigo
* */
import java.util.Objects;

public final class ProjectName {
    private final String value;

    private ProjectName(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("ProjectName cannot be blank");
        }
        this.value = value;
    }

    public static ProjectName from(String rawValue) {
        return new ProjectName(rawValue);
    }

    public void writeTo(ProjectNameConsumer consumer) {
        Objects.requireNonNull(consumer).accept(value);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProjectName)) {
            return false;
        }
        ProjectName that = (ProjectName) o;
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
    public interface ProjectNameConsumer {
        void accept(String projectName);
    }
}