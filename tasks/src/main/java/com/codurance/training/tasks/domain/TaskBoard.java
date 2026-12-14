package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.domain.report.Report;

public final class TaskBoard {
    private final Projects projects = new Projects();
    private final TaskIdGenerator ids;

    public TaskBoard(TaskIdGenerator ids) {
        this.ids = ids;
    }

    public void addProject(ProjectName name) {
        projects.add(name);
    }

    public void addTask(ProjectName projectName, Description description) {
        Project project = projects.named(projectName);
        project.add(new Task(nextFreeId(), description));
    }

    public void addTask(ProjectName projectName, TaskId id, Description description) {
        Project project = projects.named(projectName);
        if (projects.contain(id)) {
            throw new DuplicateTaskId(id);
        }
        project.add(new Task(id, description));
    }

    public void check(TaskId id) {
        projects.task(id).check();
    }

    public void uncheck(TaskId id) {
        projects.task(id).uncheck();
    }

    public void assignDeadline(TaskId id, Deadline deadline) {
        projects.task(id).assignDeadline(deadline);
    }

    public void delete(TaskId id) {
        projects.delete(id);
    }

    public Report view(TaskView view) {
        return view.render(projects);
    }

    private TaskId nextFreeId() {
        TaskId candidate = ids.next();
        while (projects.contain(candidate)) {
            candidate = ids.next();
        }
        return candidate;
    }
}
