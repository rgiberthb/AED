package com.codurance.training.tasks;

import com.codurance.training.tasks.domain.Calendar;
import com.codurance.training.tasks.domain.DomainException;
import com.codurance.training.tasks.domain.SequentialTaskIdGenerator;
import com.codurance.training.tasks.domain.TaskBoard;
import com.codurance.training.tasks.infrastructure.console.CommandParser;
import com.codurance.training.tasks.infrastructure.console.ConsoleReportPresenter;
import com.codurance.training.tasks.infrastructure.time.SystemCalendar;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.UncheckedIOException;

public final class TaskList {
    private static final String QUIT = "quit";

    private final BufferedReader in;
    private final PrintWriter out;
    private final CommandParser parser;

    public static void main(String[] args) {
        new TaskList(new BufferedReader(new InputStreamReader(System.in)), new PrintWriter(System.out)).run();
    }

    public TaskList(BufferedReader in, PrintWriter out) {
        this(in, out, new SystemCalendar());
    }

    public TaskList(BufferedReader in, PrintWriter out, Calendar calendar) {
        this.in = in;
        this.out = out;
        TaskBoard board = new TaskBoard(new SequentialTaskIdGenerator(), calendar);
        this.parser = new CommandParser(board, calendar, new ConsoleReportPresenter(out), out);
    }

    public void run() {
        while (true) {
            out.print("> ");
            out.flush();
            String line = readLine();
            if (line == null || line.equals(QUIT)) {
                break;
            }
            try {
                parser.parse(line).execute();
            } catch (DomainException | IllegalArgumentException e) {
                out.println(e.getMessage());
            }
        }
        out.flush();
    }

    private String readLine() {
        try {
            return in.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
