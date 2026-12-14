package com.codurance.training.tasks.domain;

public final class ProjectName {
    private final String value;

    public ProjectName(String value) {
        if (value == null || value.isBlank()) {
            throw new DomainException("A project name cannot be empty.");
        }
        this.value = value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ProjectName && value.equals(((ProjectName) other).value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
