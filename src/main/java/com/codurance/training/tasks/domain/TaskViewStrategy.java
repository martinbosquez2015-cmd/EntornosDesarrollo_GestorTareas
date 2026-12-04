package com.codurance.training.tasks.domain;

import java.util.List;

public interface TaskViewStrategy {
    void render(List<Project> projects, Project.ProjectRenderer projectRenderer, ViewRenderer viewRenderer);

    interface ViewRenderer {
        void renderGroupHeader(String groupTitle);
        void renderEntry(ProjectName projectName, TaskId id, TaskDescription description, boolean done, Deadline deadline);
        void renderGroupFooter();
    }
}