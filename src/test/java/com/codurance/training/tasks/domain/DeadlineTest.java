package com.codurance.training.tasks.domain;

import org.junit.Test;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicReference;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

public final class DeadlineTest {

    @Test
    public void parses_valid_iso_date_and_writes_it_out() {
        Deadline deadline = Deadline.fromIsoDate("2026-12-10");
        AtomicReference<String> captured = new AtomicReference<>();

        deadline.writeTo(captured::set);

        assertThat(captured.get(), is("2026-12-10"));
    }

    @Test
    public void compares_deadlines_by_value_and_checks_dates() {
        Deadline d1 = Deadline.fromIsoDate("2026-12-04");
        Deadline d2 = Deadline.of(LocalDate.of(2026, 12, 4));

        assertThat(d1, is(d2));
        assertThat(d1.isOn(LocalDate.of(2026, 12, 4)), is(true));
        assertThat(d1.isBefore(LocalDate.of(2026, 12, 5)), is(true));
        assertThat(d1, is(not(Deadline.fromIsoDate("2026-12-05"))));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejects_invalid_date_format() {
        Deadline.fromIsoDate("04/12/2026");
    }
}