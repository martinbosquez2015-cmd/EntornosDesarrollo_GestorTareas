package com.codurance.training.tasks.domain;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class ProjectNameTest {

    @Test
    public void creates_valid_project_name() {
        ProjectName name = ProjectName.from("secrets");
        AtomicReference<String> captured = new AtomicReference<>();

        name.writeTo(captured::set);

        assertThat(captured.get(), is("secrets"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejects_blank_project_name() {
        ProjectName.from("   ");
    }
}