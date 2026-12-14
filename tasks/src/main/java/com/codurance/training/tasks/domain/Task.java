package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.domain.report.TaskLine;

public final class Task {
    private final TaskId id;
    private final Description description;
    private boolean done;

    public Task(TaskId id, Description description) {
        this.id = id;
        this.description = description;
        this.done = false;
    }

    public void check() {
        done = true;
    }

    public void uncheck() {
        done = false;
    }

    boolean isIdentifiedBy(TaskId candidate) {
        return id.equals(candidate);
    }

    TaskLine toLine() {
        return new TaskLine(done, id.toString(), description.toString());
    }
}
