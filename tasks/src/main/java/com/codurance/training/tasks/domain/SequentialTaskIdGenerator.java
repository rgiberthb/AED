package com.codurance.training.tasks.domain;

public final class SequentialTaskIdGenerator implements TaskIdGenerator {
    private long last = 0;

    @Override
    public TaskId next() {
        last++;
        return new TaskId(Long.toString(last));
    }
}
