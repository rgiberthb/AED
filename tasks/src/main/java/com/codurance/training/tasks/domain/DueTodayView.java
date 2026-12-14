package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.domain.report.Report;
import com.codurance.training.tasks.domain.report.Section;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class DueTodayView implements TaskView {
    private final Calendar calendar;

    public DueTodayView(Calendar calendar) {
        this.calendar = calendar;
    }

    @Override
    public Report render(Projects projects) {
        LocalDate today = calendar.today();
        List<Section> sections = new ArrayList<>();
        projects.forEach(project -> project.toSection(task -> task.isPendingAndDueOn(today))
                .ifPresent(sections::add));
        return new Report(sections);
    }
}
