package com.codurance.training.tasks;

import com.codurance.training.tasks.domain.ByProjectView;
import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.DomainException;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.SequentialTaskIdGenerator;
import com.codurance.training.tasks.domain.TaskBoard;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.domain.report.Report;
import com.codurance.training.tasks.domain.report.Section;
import com.codurance.training.tasks.domain.report.TaskLine;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;

public final class TaskList {
    private static final String QUIT = "quit";

    private final TaskBoard board = new TaskBoard(new SequentialTaskIdGenerator());
    private final BufferedReader in;
    private final PrintWriter out;

    public static void main(String[] args) throws Exception {
        new TaskList().run();
    }

    public TaskList() {
        this(new BufferedReader(new InputStreamReader(System.in)), new PrintWriter(System.out));
    }

    public TaskList(BufferedReader in, PrintWriter out) {
        this.in = in;
        this.out = out;
    }

    public void run() {
        while (true) {
            out.print("> ");
            out.flush();
            String command;
            try {
                command = in.readLine();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            if (command == null || command.equals(QUIT)) {
                break;
            }
            try {
                execute(command);
            } catch (DomainException e) {
                out.println(e.getMessage());
            }
        }
    }

    private void execute(String commandLine) {
        String[] commandRest = commandLine.split(" ", 2);
        String command = commandRest[0];
        switch (command) {
            case "show":
                print(board.view(new ByProjectView()));
                break;
            case "add":
                add(commandRest[1]);
                break;
            case "check":
                board.check(new TaskId(commandRest[1]));
                break;
            case "uncheck":
                board.uncheck(new TaskId(commandRest[1]));
                break;
            case "help":
                help();
                break;
            default:
                error(command);
                break;
        }
    }

    private void print(Report report) {
        for (Section section : report.sections()) {
            out.println(section.heading());
            for (TaskLine task : section.tasks()) {
                out.printf("    [%c] %s: %s%n", (task.done() ? 'x' : ' '), task.id(), task.description());
            }
            out.println();
        }
    }

    private void add(String commandLine) {
        String[] subcommandRest = commandLine.split(" ", 2);
        String subcommand = subcommandRest[0];
        if (subcommand.equals("project")) {
            board.addProject(new ProjectName(subcommandRest[1]));
        } else if (subcommand.equals("task")) {
            String[] projectTask = subcommandRest[1].split(" ", 2);
            board.addTask(new ProjectName(projectTask[0]), new Description(projectTask[1]));
        }
    }

    private void help() {
        out.println("Commands:");
        out.println("  show");
        out.println("  add project <project name>");
        out.println("  add task <project name> <task description>");
        out.println("  check <task ID>");
        out.println("  uncheck <task ID>");
        out.println();
    }

    private void error(String command) {
        out.printf("I don't know what the command \"%s\" is.", command);
        out.println();
    }
}
