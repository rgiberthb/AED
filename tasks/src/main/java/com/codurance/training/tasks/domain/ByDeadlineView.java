package com.codurance.training.tasks.domain;

public final class ByDeadlineView extends GroupedView<Deadline> {
    @Override
    Deadline keyOf(Task task) {
        return task.deadline();
    }
}
