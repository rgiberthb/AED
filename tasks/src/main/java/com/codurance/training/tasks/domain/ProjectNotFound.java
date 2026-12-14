package com.codurance.training.tasks.domain;

public final class ProjectNotFound extends DomainException {
    public ProjectNotFound(ProjectName name) {
        super(String.format("Could not find a project with the name \"%s\".", name));
    }
}
