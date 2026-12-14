package com.codurance.training.tasks.application;

import com.codurance.training.tasks.domain.TaskBoard;
import com.codurance.training.tasks.domain.TaskId;

public final class DeleteTask implements Command {
    private final TaskBoard board;
    private final TaskId id;

    public DeleteTask(TaskBoard board, TaskId id) {
        this.board = board;
        this.id = id;
    }

    @Override
    public void execute() {
        board.delete(id);
    }
}
