package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicReference;

public final class ViewByDeadline implements TaskViewStrategy {
    @Override
    public void render(List<Project> projects, Project.ProjectRenderer projectRenderer, ViewRenderer viewRenderer) {
        Objects.requireNonNull(projects);
        Objects.requireNonNull(viewRenderer);

        Map<Deadline, List<TaskEntry>> datedGroups = new TreeMap<>((a, b) -> {
            AtomicReference<String> sa = new AtomicReference<>();
            AtomicReference<String> sb = new AtomicReference<>();
            a.writeTo(sa::set);
            b.writeTo(sb::set);
            return sa.get().compareTo(sb.get());
        });
        List<TaskEntry> withoutDeadline = new ArrayList<>();

        for (Project project : projects) {
            project.renderDetailedTasks((projectName, id, description, done, createdAt, deadline) -> {
                TaskEntry item = new TaskEntry(projectName, id, description, done, deadline);
                if (deadline == null) {
                    withoutDeadline.add(item);
                } else {
                    datedGroups.computeIfAbsent(deadline, k -> new ArrayList<>()).add(item);
                }
            });
        }

        for (Map.Entry<Deadline, List<TaskEntry>> entry : datedGroups.entrySet()) {
            AtomicReference<String> rawDeadline = new AtomicReference<>();
            entry.getKey().writeTo(rawDeadline::set);
            viewRenderer.renderGroupHeader(rawDeadline.get());
            for (TaskEntry item : entry.getValue()) {
                viewRenderer.renderEntry(item.projectName, item.id, item.description, item.done, item.deadline);
            }
            viewRenderer.renderGroupFooter();
        }

        if (!withoutDeadline.isEmpty()) {
            viewRenderer.renderGroupHeader("No deadline");
            for (TaskEntry item : withoutDeadline) {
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