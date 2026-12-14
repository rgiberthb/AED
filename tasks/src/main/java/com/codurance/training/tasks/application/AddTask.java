package com.codurance.training.tasks.application;

import com.codurance.training.tasks.domain.Description;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.TaskBoard;

public final class AddTask implements Command {
    private final TaskBoard board;
    private final ProjectName project;
    private final Description description;

    public AddTask(TaskBoard board, ProjectName project, Description description) {
        this.board = board;
        this.project = project;
        this.description = description;
    }

    @Override
    public void execute() {
        board.addTask(project, description);
    }
}
