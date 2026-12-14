package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.domain.report.Section;
import com.codurance.training.tasks.domain.report.TaskLine;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class Project {
    private final ProjectName name;
    private final List<Task> tasks = new ArrayList<>();

    public Project(ProjectName name) {
        this.name = name;
    }

    void add(Task task) {
        tasks.add(task);
    }

    void forEachTask(Consumer<Task> action) {
        tasks.forEach(action);
    }

    void remove(Task task) {
        tasks.remove(task);
    }

    Optional<Task> find(TaskId id) {
        return tasks.stream().filter(task -> task.isIdentifiedBy(id)).findFirst();
    }

    Section toSection() {
        List<TaskLine> lines = new ArrayList<>();
        for (Task task : tasks) {
            lines.add(task.toLine());
        }
        return new Section(name.toString(), lines);
    }

    Optional<Section> toSection(Predicate<Task> criterion) {
        List<TaskLine> lines = new ArrayList<>();
        for (Task task : tasks) {
            if (criterion.test(task)) {
                lines.add(task.toLine());
            }
        }
        return lines.isEmpty() ? Optional.empty() : Optional.of(new Section(name.toString(), lines));
    }
}
