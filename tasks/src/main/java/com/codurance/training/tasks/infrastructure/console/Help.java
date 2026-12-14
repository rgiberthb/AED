package com.codurance.training.tasks.infrastructure.console;

import com.codurance.training.tasks.application.Command;
import java.io.PrintWriter;

final class Help implements Command {
    private final PrintWriter out;

    Help(PrintWriter out) {
        this.out = out;
    }

    @Override
    public void execute() {
        out.println("Commands:");
        out.println("  view by project");
        out.println("  view by date");
        out.println("  view by deadline");
        out.println("  add project <project name>");
        out.println("  add task <project name> <task description>");
        out.println("  add task <project name> --id <task ID> <task description>   (ID: letters and digits only)");
        out.println("  check <task ID>");
        out.println("  uncheck <task ID>");
        out.println("  deadline <task ID> <date>   (date as yyyy-mm-dd)");
        out.println("  today");
        out.println("  delete <task ID>");
        out.println();
    }
}
