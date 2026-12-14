package com.codurance.training.tasks.application;

import com.codurance.training.tasks.domain.TaskBoard;
import com.codurance.training.tasks.domain.TaskId;

public final class UncheckTask implements Command {
    private final TaskBoard board;
    private final TaskId id;

    public UncheckTask(TaskBoard board, TaskId id) {
        this.board = board;
        this.id = id;
    }

    @Override
    public void execute() {
        board.uncheck(id);
    }
}
