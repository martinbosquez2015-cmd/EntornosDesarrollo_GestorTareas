package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/*
 * Encapsula el nombre del proyecto y su lista interna de tareas, ocultando la estructura List<Task>.
 * */
public final class Project {
    private final ProjectName name;
    private final List<Task> tasks = new ArrayList<>();

    public Project(ProjectName name) {
        this.name = Objects.requireNonNull(name);
    }

    public boolean hasName(ProjectName candidateName) {
        return name.equals(candidateName);
    }

    public void addTask(Task task) {
        tasks.add(Objects.requireNonNull(task));
    }

    public boolean markTaskAsDone(TaskId taskId) {
        for (Task task : tasks) {
            if (task.hasId(taskId)) {
                task.markAsDone();
                return true;
            }
        }
        return false;
    }

    public boolean markTaskAsPending(TaskId taskId) {
        for (Task task : tasks) {
            if (task.hasId(taskId)) {
                task.markAsPending();
                return true;
            }
        }
        return false;
    }

    public boolean assignDeadline(TaskId taskId, Deadline deadline) {
        for (Task task : tasks) {
            if (task.hasId(taskId)) {
                task.assignDeadline(deadline);
                return true;
            }
        }
        return false;
    }

    public void renderTo(ProjectRenderer renderer) {
        Objects.requireNonNull(renderer).renderProjectHeader(name);
        for (Task task : tasks) {
            task.renderTo(renderer::renderTask);
        }
        renderer.renderProjectFooter();
    }

    public void renderTodayTasks(LocalDate today, TodayTaskRenderer renderer) {
        Objects.requireNonNull(today);
        Objects.requireNonNull(renderer);
        for (Task task : tasks) {
            if (task.isPendingDueOn(today)) {
                task.renderTo((id, description, done, deadline) ->
                        renderer.renderTodayTask(name, id, description, deadline));
            }
        }
    }
    public boolean hasTask(TaskId candidateId) {
        for (Task task : tasks) {
            if (task.hasId(candidateId)) {
                return true;
            }
        }
        return false;
    }
    public boolean deleteTask(TaskId taskId) {
        return tasks.removeIf(task -> task.hasId(taskId));
    }

    public void renderDetailedTasks(DetailedProjectTaskRenderer renderer) {
        Objects.requireNonNull(renderer);
        for (Task task : tasks) {
            task.renderWithDatesTo((id, description, done, createdAt, deadline) ->
                    renderer.renderDetailedTask(name, id, description, done, createdAt, deadline));
        }
    }

    @FunctionalInterface
    public interface DetailedProjectTaskRenderer {
        void renderDetailedTask(
                ProjectName projectName,
                TaskId id,
                TaskDescription description,
                boolean done,
                CreationDate createdAt,
                Deadline deadline
        );
    }
    @FunctionalInterface
    public interface TodayTaskRenderer {
        void renderTodayTask(ProjectName projectName, TaskId id, TaskDescription description, Deadline deadline);
    }

    public interface ProjectRenderer {
        void renderProjectHeader(ProjectName name);
        void renderTask(TaskId id, TaskDescription description, boolean done, Deadline deadline);
        void renderProjectFooter();
    }
}

