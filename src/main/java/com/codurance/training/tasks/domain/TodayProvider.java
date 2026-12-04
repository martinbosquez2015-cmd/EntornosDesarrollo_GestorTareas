package com.codurance.training.tasks.domain;

import java.time.LocalDate;

@FunctionalInterface
public interface TodayProvider {
    LocalDate today();

    static TodayProvider systemDefault() {
        return LocalDate::now;
    }
}