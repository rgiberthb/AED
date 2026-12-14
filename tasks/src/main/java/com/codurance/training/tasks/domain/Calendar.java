package com.codurance.training.tasks.domain;

import java.time.LocalDate;

@FunctionalInterface
public interface Calendar {
    LocalDate today();
}
