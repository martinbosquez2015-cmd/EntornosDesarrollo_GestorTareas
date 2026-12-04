package com.codurance.training.tasks.domain;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;

public final class TaskBookTodayTest {

    @Test
    public void shows_only_pending_tasks_due_today() {
        LocalDate fixedToday = LocalDate.of(2026, 12, 4);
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


        book.addProject(ProjectName.from("work"));
        book.addTask(ProjectName.from("work"), TaskDescription.from("Due today pending"));
        book.addTask(ProjectName.from("work"), TaskDescription.from("Due today done"));
        book.addTask(ProjectName.from("work"), TaskDescription.from("Due tomorrow"));
        book.addTask(ProjectName.from("work"), TaskDescription.from("No deadline"));

        book.assignDeadline(TaskId.sequential(1), Deadline.of(fixedToday));
        book.assignDeadline(TaskId.sequential(2), Deadline.of(fixedToday));
        book.check(TaskId.sequential(2));
        book.assignDeadline(TaskId.sequential(3), Deadline.of(fixedToday.plusDays(1)));

        List<String> shown = new ArrayList<>();
        book.showToday(() -> fixedToday, (projectName, id, description, deadline) -> {
            AtomicReference<String> rawId = new AtomicReference<>();
            AtomicReference<String> rawDesc = new AtomicReference<>();
            id.writeTo(rawId::set);
            description.writeTo(rawDesc::set);
            shown.add(rawId.get() + ": " + rawDesc.get());
        });

        assertThat(shown, hasSize(1));
        assertThat(shown, contains("1: Due today pending"));
        assertThat(fixedToday.getYear(), is(2026));
    }
}