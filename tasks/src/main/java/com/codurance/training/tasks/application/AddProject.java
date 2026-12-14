package com.codurance.training.tasks.application;

import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.TaskBoard;

public final class AddProject implements Command {
    private final TaskBoard board;
    private final ProjectName name;

    public AddProject(TaskBoard board, ProjectName name) {
        this.board = board;
        this.name = name;
    }

    @Override
    public void execute() {
        board.addProject(name);
    }
}
