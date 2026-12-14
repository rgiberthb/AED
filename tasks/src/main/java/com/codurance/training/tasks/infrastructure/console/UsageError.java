package com.codurance.training.tasks.infrastructure.console;

final class UsageError extends IllegalArgumentException {
    UsageError(String usage) {
        super("Usage: " + usage);
    }
}
