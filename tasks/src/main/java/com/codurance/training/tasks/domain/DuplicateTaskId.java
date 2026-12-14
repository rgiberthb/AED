package com.codurance.training.tasks.domain;

public final class DuplicateTaskId extends DomainException {
    public DuplicateTaskId(TaskId id) {
        super(String.format("A task with an ID of %s already exists.", id));
    }
}
