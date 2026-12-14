package com.codurance.training.tasks.infrastructure.console;

import com.codurance.training.tasks.application.ReportPresenter;
import com.codurance.training.tasks.domain.report.Report;
import com.codurance.training.tasks.domain.report.Section;
import com.codurance.training.tasks.domain.report.TaskLine;
import java.io.PrintWriter;

public final class ConsoleReportPresenter implements ReportPresenter {
    private final PrintWriter out;

    public ConsoleReportPresenter(PrintWriter out) {
        this.out = out;
    }

    @Override
    public void present(Report report) {
        for (Section section : report.sections()) {
            out.println(section.heading());
            for (TaskLine task : section.tasks()) {
                out.printf("    [%c] %s: %s%n", task.done() ? 'x' : ' ', task.id(), task.description());
            }
            out.println();
        }
    }
}
