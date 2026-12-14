package com.codurance.training.tasks.application;

import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.TaskBoard;
import com.codurance.training.tasks.domain.TaskId;

public final class AddTaskWithId implements Command {
    private final TaskBoard board;
    private final ProjectName project;
    private final TaskId id;
    private final Description description;

    public AddTaskWithId(TaskBoard board, ProjectName project, TaskId id, Description description) {
        this.board = board;
        this.project = project;
        this.id = id;
        this.description = description;
    }

    @Override
    public void execute() {
        board.addTask(project, id, description);
    }
}
