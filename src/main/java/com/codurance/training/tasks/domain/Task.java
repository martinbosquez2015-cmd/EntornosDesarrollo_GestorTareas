package com.codurance.training.tasks.domain;

import java.util.Objects;

public final class Task {
    private final TaskId id;
    private final TaskDescription description;
    private boolean done;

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

    public boolean hasId(TaskId candidateId) {
        return id.equals(candidateId);
    }

    public void renderTo(TaskRenderer renderer) {
        Objects.requireNonNull(renderer).render(id, description, done);
    }

    @FunctionalInterface
    public interface TaskRenderer {
        void render(TaskId id, TaskDescription description, boolean done);
    }
}