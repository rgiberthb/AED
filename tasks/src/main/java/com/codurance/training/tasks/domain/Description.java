package com.codurance.training.tasks.domain;

public final class Description {
    private final String value;

    public Description(String value) {
        if (value == null || value.isBlank()) {
            throw new DomainException("A task description cannot be empty.");
        }
        this.value = value;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Description && value.equals(((Description) other).value);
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
