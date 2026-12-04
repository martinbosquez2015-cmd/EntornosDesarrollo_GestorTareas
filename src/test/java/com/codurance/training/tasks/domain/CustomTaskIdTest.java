package com.codurance.training.tasks.domain;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

public final class CustomTaskIdTest {

    @Test
    public void creates_task_with_custom_alphanumeric_id_and_checks_it() {
        TaskBook book = new TaskBook(new TaskBook.TaskFeedback() {
            @Override
            public void projectNotFound(ProjectName projectName) {
            }

            @Override
            public void taskNotFound(TaskId taskId) {
            }

            @Override
            public void duplicateTaskId(TaskId taskId) {
            }
        });

        book.addProject(ProjectName.from("backend"));
        book.addTask(ProjectName.from("backend"), TaskId.from("API01"), TaskDescription.from("Implement auth"));
        book.check(TaskId.from("API01"));

        List<String> lines = new ArrayList<>();
        book.showAll(new Project.ProjectRenderer() {
            @Override
            public void renderProjectHeader(ProjectName name) {
                name.writeTo(lines::add);
            }

            @Override
            public void renderTask(TaskId id, TaskDescription description, boolean done, Deadline deadline) {
                AtomicReference<String> rawId = new AtomicReference<>();
                AtomicReference<String> rawDesc = new AtomicReference<>();
                id.writeTo(rawId::set);
                description.writeTo(rawDesc::set);
                lines.add((done ? "[x] " : "[ ] ") + rawId.get() + ": " + rawDesc.get());
            }

            @Override
            public void renderProjectFooter() {
            }
        });

        assertThat(lines, contains("backend", "[x] API01: Implement auth"));
    }
}