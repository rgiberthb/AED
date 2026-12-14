package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.domain.report.Report;
import com.codurance.training.tasks.domain.report.Section;
import java.util.ArrayList;
import java.util.List;

public final class ByProjectView implements TaskView {
    @Override
    public Report render(Projects projects) {
        List<Section> sections = new ArrayList<>();
        projects.forEach(project -> sections.add(project.toSection()));
        return new Report(sections);
    }
}
