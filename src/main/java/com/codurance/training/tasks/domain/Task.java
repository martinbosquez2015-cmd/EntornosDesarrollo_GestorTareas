package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.util.Objects;

public final class Task {
    private final TaskId id;
    private final TaskDescription description;
    private final CreationDate createdAt;
    private boolean done;
    private Deadline deadline;

    public Task(TaskId id, TaskDescription description, CreationDate createdAt) {
        this.id = Objects.requireNonNull(id);
        this.description = Objects.requireNonNull(description);
        this.createdAt = Objects.requireNonNull(createdAt);
        this.done = false;
    }

    public void markAsDone() {
        this.done = true;
    }

    public void markAsPending() {
        this.done = false;
    }

    public void assignDeadline(Deadline deadline) {
        this.deadline = Objects.requireNonNull(deadline);
    }

    public boolean hasId(TaskId candidateId) {
        return id.equals(candidateId);
    }

    public boolean isPendingDueOn(LocalDate targetDate) {
        Objects.requireNonNull(targetDate);
        return !done && deadline != null && deadline.isOn(targetDate);
    }

    public void renderTo(TaskRenderer renderer) {
        Objects.requireNonNull(renderer).render(id, description, done, deadline);
    }

    public void renderWithDatesTo(DetailedTaskRenderer renderer) {
        Objects.requireNonNull(renderer).render(id, description, done, createdAt, deadline);
    }

    @FunctionalInterface
    public interface TaskRenderer {
        void render(TaskId id, TaskDescription description, boolean done, Deadline deadline);
    }

    @FunctionalInterface
    public interface DetailedTaskRenderer {
        void render(TaskId id, TaskDescription description, boolean done, CreationDate createdAt, Deadline deadline);
    }
}