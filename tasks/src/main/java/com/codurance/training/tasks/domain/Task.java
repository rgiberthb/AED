package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.domain.report.TaskLine;
import java.time.LocalDate;

public final class Task {
    private final TaskId id;
    private final Description description;
    private boolean done;
    private Deadline deadline;

    public Task(TaskId id, Description description) {
        this.id = id;
        this.description = description;
        this.done = false;
        this.deadline = Deadline.none();
    }

    public void check() {
        done = true;
    }

    public void uncheck() {
        done = false;
    }

    public void assignDeadline(Deadline deadline) {
        this.deadline = deadline;
    }

    boolean isIdentifiedBy(TaskId candidate) {
        return id.equals(candidate);
    }

    boolean isPendingAndDueOn(LocalDate day) {
        return !done && deadline.falls(day);
    }

    TaskLine toLine() {
        return new TaskLine(done, id.toString(), description.toString());
    }
}
