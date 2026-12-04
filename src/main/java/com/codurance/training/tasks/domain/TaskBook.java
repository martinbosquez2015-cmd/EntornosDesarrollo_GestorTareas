package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class TaskBook {
    private final List<Project> projects = new ArrayList<>();
    private final TaskFeedback feedback;
    private long lastSequentialId = 0;

    public TaskBook(TaskFeedback feedback) {
        this.feedback = Objects.requireNonNull(feedback);
    }

    public void addProject(ProjectName projectName) {
        Objects.requireNonNull(projectName);
        projects.add(new Project(projectName));
    }

    public void addTask(ProjectName projectName, TaskDescription description) {
        addTask(projectName, nextId(), description);
    }

    public void addTask(ProjectName projectName, TaskId taskId, TaskDescription description) {
        Objects.requireNonNull(projectName);
        Objects.requireNonNull(taskId);
        Objects.requireNonNull(description);

        Project project = findProjectByName(projectName);
        if (project == null) {
            feedback.projectNotFound(projectName);
            return;
        }
        if (containsTaskId(taskId)) {
            feedback.duplicateTaskId(taskId);
            return;
        }
        project.addTask(new Task(taskId, description));
    }

    private boolean containsTaskId(TaskId candidateId) {
        for (Project project : projects) {
            if (project.hasTask(candidateId)) {
                return true;
            }
        }
        return false;
    }
    public void check(TaskId taskId) {
        Objects.requireNonNull(taskId);
        for (Project project : projects) {
            if (project.markTaskAsDone(taskId)) {
                return;
            }
        }
        feedback.taskNotFound(taskId);
    }

    public void uncheck(TaskId taskId) {
        Objects.requireNonNull(taskId);
        for (Project project : projects) {
            if (project.markTaskAsPending(taskId)) {
                return;
            }
        }
        feedback.taskNotFound(taskId);
    }

    public void assignDeadline(TaskId taskId, Deadline deadline) {
        Objects.requireNonNull(taskId);
        Objects.requireNonNull(deadline);
        for (Project project : projects) {
            if (project.assignDeadline(taskId, deadline)) {
                return;
            }
        }
        feedback.taskNotFound(taskId);
    }

    public void showAll(Project.ProjectRenderer renderer) {
        Objects.requireNonNull(renderer);
        for (Project project : projects) {
            project.renderTo(renderer);
        }
    }

    private Project findProjectByName(ProjectName candidate) {
        for (Project project : projects) {
            if (project.hasName(candidate)) {
                return project;
            }
        }
        return null;
    }

    private TaskId nextId() {
        return TaskId.sequential(++lastSequentialId);
    }

    public void showToday(TodayProvider todayProvider, Project.TodayTaskRenderer renderer) {
        Objects.requireNonNull(todayProvider);
        Objects.requireNonNull(renderer);
        LocalDate currentDate = todayProvider.today();
        for (Project project : projects) {
            project.renderTodayTasks(currentDate, renderer);
        }
    }

    public interface TaskFeedback {
        void projectNotFound(ProjectName projectName);
        void taskNotFound(TaskId taskId);
        void duplicateTaskId(TaskId taskId);
    }
}