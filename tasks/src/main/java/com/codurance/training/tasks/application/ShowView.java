package com.codurance.training.tasks.application;

import com.codurance.training.tasks.domain.TaskBoard;
import com.codurance.training.tasks.domain.TaskView;

public final class ShowView implements Command {
    private final TaskBoard board;
    private final TaskView view;
    private final ReportPresenter presenter;

    public ShowView(TaskBoard board, TaskView view, ReportPresenter presenter) {
        this.board = board;
        this.view = view;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        presenter.present(board.view(view));
    }
}
