package com.codurance.training.tasks.domain;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class TaskDescriptionTest {

    @Test
    public void creates_valid_description() {
        TaskDescription description = TaskDescription.from("Eat more donuts.");
        AtomicReference<String> captured = new AtomicReference<>();

        description.writeTo(captured::set);

        assertThat(captured.get(), is("Eat more donuts."));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejects_null_description() {
        TaskDescription.from(null);
    }
}