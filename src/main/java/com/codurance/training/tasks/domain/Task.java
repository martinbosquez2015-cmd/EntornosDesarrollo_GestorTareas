package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.util.Objects;

public final class Task {
    private final TaskId id;
    private final TaskDescription description;
    private boolean done;
    private Deadline deadline;

    public Task(TaskId id, TaskDescription description) {
        this.id = Objects.requireNonNull(id);
        this.description = Objects.requireNonNull(description);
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

    @FunctionalInterface
    public interface TaskRenderer {
        void render(TaskId id, TaskDescription description, boolean done, Deadline deadline);
    }
}