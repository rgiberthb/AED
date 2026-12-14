package com.codurance.training.tasks.infrastructure.console;

final class Arguments {
    private final String text;

    Arguments(String text) {
        this.text = text == null ? "" : text.trim();
    }

    String first() {
        int space = text.indexOf(' ');
        return space < 0 ? text : text.substring(0, space);
    }

    Arguments rest() {
        int space = text.indexOf(' ');
        return new Arguments(space < 0 ? "" : text.substring(space + 1));
    }

    boolean isEmpty() {
        return text.isEmpty();
    }

    String all() {
        return text;
    }

    String requireFirst(String usage) {
        if (isEmpty()) {
            throw new UsageError(usage);
        }
        return first();
    }

    String requireAll(String usage) {
        if (isEmpty()) {
            throw new UsageError(usage);
        }
        return text;
    }
}
