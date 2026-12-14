package com.codurance.training.tasks.domain;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

public final class Projects {
    private final Map<ProjectName, Project> byName = new LinkedHashMap<>();

    void add(ProjectName name) {
        if (byName.containsKey(name)) {
            throw new DuplicateProject(name);
        }
        byName.put(name, new Project(name));
    }

    Project named(ProjectName name) {
        Project project = byName.get(name);
        if (project == null) {
            throw new ProjectNotFound(name);
        }
        return project;
    }

    Task task(TaskId id) {
        for (Project project : byName.values()) {
            Optional<Task> task = project.find(id);
            if (task.isPresent()) {
                return task.get();
            }
        }
        throw new TaskNotFound(id);
    }

    void delete(TaskId id) {
        for (Project project : byName.values()) {
            Optional<Task> task = project.find(id);
            if (task.isPresent()) {
                project.remove(task.get());
                return;
            }
        }
        throw new TaskNotFound(id);
    }

    boolean contain(TaskId id) {
        return byName.values().stream().anyMatch(project -> project.find(id).isPresent());
    }

    void forEach(Consumer<Project> action) {
        byName.values().forEach(action);
    }

    void forEachTask(Consumer<Task> action) {
        byName.values().forEach(project -> project.forEachTask(action));
    }
}
