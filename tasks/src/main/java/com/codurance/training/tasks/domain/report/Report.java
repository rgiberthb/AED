package com.codurance.training.tasks.domain.report;

import java.util.List;

public record Report(List<Section> sections) {
    public Report {
        sections = List.copyOf(sections);
    }
}
