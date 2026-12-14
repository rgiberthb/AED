package com.codurance.training.tasks.domain;

public final class ByDeadlineView extends GroupedView<Deadline> {
    private static final String WITHOUT_DEADLINE = "No deadline";

    @Override
    Deadline keyOf(Task task) {
        return task.deadline();
    }

    @Override
    String headingOf(Deadline deadline) {
        return deadline.isSet() ? deadline.toString() : WITHOUT_DEADLINE;
    }
}
