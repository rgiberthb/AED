package com.codurance.training.tasks.domain;

public final class ByCreationDateView extends GroupedView<CreatedAt> {
    @Override
    CreatedAt keyOf(Task task) {
        return task.createdAt();
    }
}
