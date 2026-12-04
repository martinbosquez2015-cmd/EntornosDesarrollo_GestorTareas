package com.codurance.training.tasks.domain;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.is;

public final class TaskBookTest {

    @Test
    public void adds_tasks_to_existing_project_and_marks_them_done() {
        List<String> renderedLines = new ArrayList<>();
        TaskBook book = new TaskBook(new NoOpFeedback());

        book.addProject(ProjectName.from("training"));
        book.addTask(ProjectName.from("training"), TaskDescription.from("SOLID"));
        book.check(TaskId.sequential(1));

        book.showAll(new Project.ProjectRenderer() {
            @Override
            public void renderProjectHeader(ProjectName name) {
                name.writeTo(renderedLines::add);
            }

            @Override
            public void renderTask(TaskId id, TaskDescription description, boolean done, Deadline deadline) {
                AtomicReference<String> rawId = new AtomicReference<>();
                AtomicReference<String> rawDesc = new AtomicReference<>();
                id.writeTo(rawId::set);
                description.writeTo(rawDesc::set);
                String line = (done ? "[x] " : "[ ] ") + rawId.get() + ": " + rawDesc.get();
                if (deadline != null) {
                    AtomicReference<String> rawDeadline = new AtomicReference<>();
                    deadline.writeTo(rawDeadline::set);
                    line = line + " (deadline: " + rawDeadline.get() + ")";
                }
                renderedLines.add(line);


            }

            @Override
            public void renderProjectFooter() {
            }

        });

        assertThat(renderedLines, contains("training", "[x] 1: SOLID"));
    }

    @Test
    public void notifies_when_project_is_missing() {
        AtomicReference<ProjectName> missingProject = new AtomicReference<>();
        TaskBook book = new TaskBook(new TaskBook.TaskFeedback() {
            @Override
            public void projectNotFound(ProjectName projectName) {
                missingProject.set(projectName);
            }

            @Override
            public void taskNotFound(TaskId taskId) {
            }
            @Override
            public void duplicateTaskId(TaskId taskId) {
            }
        });

        book.addTask(ProjectName.from("ghost"), TaskDescription.from("Task"));

        assertThat(missingProject.get(), is(ProjectName.from("ghost")));
    }

    private static final class NoOpFeedback implements TaskBook.TaskFeedback {
        @Override
        public void projectNotFound(ProjectName projectName) {
        }

        @Override
        public void taskNotFound(TaskId taskId) {
        }
        @Override
        public void duplicateTaskId(TaskId taskId) {
        }
    }
}