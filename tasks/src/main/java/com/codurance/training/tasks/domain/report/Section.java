package com.codurance.training.tasks.domain.report;

import java.util.List;

public record Section(String heading, List<TaskLine> tasks) {
    public Section {
        tasks = List.copyOf(tasks);
    }
}
