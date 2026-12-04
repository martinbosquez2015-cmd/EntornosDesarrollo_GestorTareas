package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicReference;

public final class ViewByProject implements TaskViewStrategy {
    @Override
    public void render(List<Project> projects, Project.ProjectRenderer projectRenderer, ViewRenderer viewRenderer) {
        Objects.requireNonNull(projects);
        Objects.requireNonNull(projectRenderer);
        for (Project project : projects) {
            project.renderTo(projectRenderer);
        }
    }
}