package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicReference;

public final class ViewByCreationDate implements TaskViewStrategy {
    @Override
    public void render(List<Project> projects, Project.ProjectRenderer projectRenderer, ViewRenderer viewRenderer) {
        Objects.requireNonNull(projects);
        Objects.requireNonNull(viewRenderer);

        Map<CreationDate, List<TaskEntry>> grouped = new TreeMap<>();
        for (Project project : projects) {
            project.renderDetailedTasks((projectName, id, description, done, createdAt, deadline) ->
                    grouped.computeIfAbsent(createdAt, k -> new ArrayList<>())
                            .add(new TaskEntry(projectName, id, description, done, deadline)));
        }

        for (Map.Entry<CreationDate, List<TaskEntry>> entry : grouped.entrySet()) {
            AtomicReference<String> rawDate = new AtomicReference<>();
            entry.getKey().writeTo(rawDate::set);
            viewRenderer.renderGroupHeader(rawDate.get());
            for (TaskEntry item : entry.getValue()) {
                viewRenderer.renderEntry(item.projectName, item.id, item.description, item.done, item.deadline);
            }
            viewRenderer.renderGroupFooter();
        }
    }

    private static final class TaskEntry {
        private final ProjectName projectName;
        private final TaskId id;
        private final TaskDescription description;
        private final boolean done;
        private final Deadline deadline;

        private TaskEntry(ProjectName projectName, TaskId id, TaskDescription description, boolean done, Deadline deadline) {
            this.projectName = projectName;
            this.id = id;
            this.description = description;
            this.done = done;
            this.deadline = deadline;
        }
    }
}