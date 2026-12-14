package com.codurance.training.tasks.application;

import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.TaskBoard;
import com.codurance.training.tasks.domain.TaskId;

public final class AssignDeadline implements Command {
    private final TaskBoard board;
    private final TaskId id;
    private final Deadline deadline;

    public AssignDeadline(TaskBoard board, TaskId id, Deadline deadline) {
        this.board = board;
        this.id = id;
        this.deadline = deadline;
    }

    @Override
    public void execute() {
        board.assignDeadline(id, deadline);
    }
}
