package com.codurance.training.tasks.domain;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

public final class TaskIdTest {

    @Test
    public void creates_sequential_id_and_preserves_value() {
        TaskId id = TaskId.sequential(1);
        AtomicReference<String> captured = new AtomicReference<>();

        id.writeTo(captured::set);

        assertThat(captured.get(), is("1"));
    }

    @Test
    public void compares_task_ids_by_value() {
        assertThat(TaskId.from("42"), is(TaskId.sequential(42)));
        assertThat(TaskId.from("abc123"), is(TaskId.from("abc123")));
        assertThat(TaskId.from("1"), is(not(TaskId.from("2"))));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejects_id_with_spaces() {
        TaskId.from("task 1");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejects_id_with_special_characters() {
        TaskId.from("task-1!");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejects_non_positive_sequential_id() {
        TaskId.sequential(0);
    }
}