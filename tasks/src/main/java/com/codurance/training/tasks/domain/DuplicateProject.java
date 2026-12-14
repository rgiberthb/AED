package com.codurance.training.tasks.domain;

public final class DuplicateProject extends DomainException {
    public DuplicateProject(ProjectName name) {
        super(String.format("A project with the name \"%s\" already exists.", name));
    }
}
