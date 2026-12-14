package com.codurance.training.tasks.domain;

public final class TaskId {
    private final String value;

    public TaskId(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Task ID cannot be empty");
        }
        if (!value.matches("[a-zA-Z0-9]+")) {
            throw new IllegalArgumentException("Task ID can only contain letters and numbers");
        }
        this.value = value;
    }

    public String asString() {
        return value;
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        TaskId taskId = (TaskId) other;
        return value.equals(taskId.value);
    }

    public int hashCode() {
        return value.hashCode();
    }

    public String toString() {
        return value;
    }
}
