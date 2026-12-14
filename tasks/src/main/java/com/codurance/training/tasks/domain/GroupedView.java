package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.domain.report.Report;
import com.codurance.training.tasks.domain.report.Section;
import com.codurance.training.tasks.domain.report.TaskLine;
import java.util.ArrayList;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

abstract class GroupedView<K extends Comparable<K>> implements TaskView {
    @Override
    public final Report render(Projects projects) {
        SortedMap<K, List<TaskLine>> groups = new TreeMap<>();
        projects.forEachTask(task -> groups.computeIfAbsent(keyOf(task), key -> new ArrayList<>()).add(task.toLine()));
        List<Section> sections = new ArrayList<>();
        groups.forEach((key, lines) -> sections.add(new Section(headingOf(key), lines)));
        return new Report(sections);
    }

    abstract K keyOf(Task task);

    String headingOf(K key) {
        return key.toString();
    }
}
