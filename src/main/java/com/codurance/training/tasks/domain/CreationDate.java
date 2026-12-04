package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.util.Objects;

public final class CreationDate implements Comparable<CreationDate> {
    private final LocalDate date;

    private CreationDate(LocalDate date) {
        this.date = Objects.requireNonNull(date);
    }

    public static CreationDate of(LocalDate date) {
        return new CreationDate(date);
    }

    public void writeTo(Deadline.DeadlineConsumer consumer) {
        Objects.requireNonNull(consumer).accept(date.toString());
    }

    @Override
    public int compareTo(CreationDate other) {
        return this.date.compareTo(other.date);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CreationDate)) {
            return false;
        }
        CreationDate that = (CreationDate) o;
        return date.equals(that.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date);
    }

    @Override
    public String toString() {
        return date.toString();
    }
}