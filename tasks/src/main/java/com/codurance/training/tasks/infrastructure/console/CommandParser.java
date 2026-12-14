package com.codurance.training.tasks.infrastructure.console;

import com.codurance.training.tasks.application.AddProject;
import com.codurance.training.tasks.application.AddTask;
import com.codurance.training.tasks.application.AddTaskWithId;
import com.codurance.training.tasks.application.AssignDeadline;
import com.codurance.training.tasks.application.CheckTask;
import com.codurance.training.tasks.application.Command;
import com.codurance.training.tasks.application.DeleteTask;
import com.codurance.training.tasks.application.ReportPresenter;
import com.codurance.training.tasks.application.ShowView;
import com.codurance.training.tasks.application.UncheckTask;
import com.codurance.training.tasks.domain.ByProjectView;
import com.codurance.training.tasks.domain.Calendar;
import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.DueTodayView;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.TaskBoard;
import com.codurance.training.tasks.domain.TaskId;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public final class CommandParser {
    private static final String CUSTOM_ID_FLAG = "--id";

    private final Map<String, Function<Arguments, Command>> commands = new LinkedHashMap<>();
    private final PrintWriter out;

    public CommandParser(TaskBoard board, Calendar calendar, ReportPresenter presenter, PrintWriter out) {
        this.out = out;
        commands.put("show", args -> new ShowView(board, new ByProjectView(), presenter));
        commands.put("add", args -> add(board, args));
        commands.put("check", args -> new CheckTask(board, taskId(args, "check <task ID>")));
        commands.put("uncheck", args -> new UncheckTask(board, taskId(args, "uncheck <task ID>")));
        commands.put("deadline", args -> deadline(board, args));
        commands.put("delete", args -> new DeleteTask(board, taskId(args, "delete <task ID>")));
        commands.put("today", args -> new ShowView(board, new DueTodayView(calendar), presenter));
        commands.put("help", args -> new Help(out));
    }

    public Command parse(String line) {
        Arguments arguments = new Arguments(line);
        String keyword = arguments.first();
        Function<Arguments, Command> factory = commands.get(keyword);
        if (factory == null) {
            return () -> out.printf("I don't know what the command \"%s\" is.%n", keyword);
        }
        return factory.apply(arguments.rest());
    }

    private static Command add(TaskBoard board, Arguments args) {
        String what = args.first();
        Arguments rest = args.rest();
        if (what.equals("project")) {
            return new AddProject(board, new ProjectName(rest.requireAll("add project <project name>")));
        }
        if (what.equals("task")) {
            String usage = "add task <project name> [--id <task ID>] <task description>";
            ProjectName project = new ProjectName(rest.requireFirst(usage));
            Arguments task = rest.rest();
            if (task.first().equals(CUSTOM_ID_FLAG)) {
                TaskId id = new TaskId(task.rest().requireFirst(usage));
                return new AddTaskWithId(board, project, id, new Description(task.rest().rest().requireAll(usage)));
            }
            return new AddTask(board, project, new Description(task.requireAll(usage)));
        }
        throw new UsageError("add project <project name> | add task <project name> [--id <task ID>] <task description>");
    }

    private static Command deadline(TaskBoard board, Arguments args) {
        String usage = "deadline <task ID> <date>";
        TaskId id = new TaskId(args.requireFirst(usage));
        return new AssignDeadline(board, id, deadline(args.rest().requireAll(usage)));
    }

    private static Deadline deadline(String text) {
        try {
            return new Deadline(LocalDate.parse(text));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    String.format("Invalid date \"%s\": use the format yyyy-mm-dd.", text));
        }
    }

    private static TaskId taskId(Arguments args, String usage) {
        return new TaskId(args.requireFirst(usage));
    }
}
