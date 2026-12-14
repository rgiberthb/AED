package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.domain.report.Report;

public interface TaskView {
    Report render(Projects projects);
}
