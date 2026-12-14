package com.codurance.training.tasks.domain;

public final class TaskNotFound extends DomainException {
    public TaskNotFound(TaskId id) {
        super(String.format("Could not find a task with an ID of %s.", id));
    }
}
