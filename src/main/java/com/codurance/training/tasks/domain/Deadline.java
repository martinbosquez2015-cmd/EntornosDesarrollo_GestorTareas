package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;

public final class Deadline {
    private final LocalDate date;

    private Deadline(LocalDate date) {
        this.date = Objects.requireNonNull(date);
    }

    public static Deadline fromIsoDate(String rawDate) {
        if (rawDate == null || rawDate.trim().isEmpty()) {
            throw new IllegalArgumentException("Deadline date cannot be blank");
        }
        try {
            return new Deadline(LocalDate.parse(rawDate.trim()));
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid deadline date format (expected yyyy-MM-dd): " + rawDate, ex);
        }
    }

    public static Deadline of(LocalDate date) {
        return new Deadline(date);
    }

    public boolean isOn(LocalDate targetDate) {
        return date.equals(Objects.requireNonNull(targetDate));
    }

    public boolean isBefore(LocalDate targetDate) {
        return date.isBefore(Objects.requireNonNull(targetDate));
    }

    public void writeTo(DeadlineConsumer consumer) {
        Objects.requireNonNull(consumer).accept(date.toString());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Deadline)) {
            return false;
        }
        Deadline deadline = (Deadline) o;
        return date.equals(deadline.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date);
    }

    @Override
    public String toString() {
        return date.toString();
    }

    @FunctionalInterface
    public interface DeadlineConsumer {
        void accept(String isoDate);
    }
}