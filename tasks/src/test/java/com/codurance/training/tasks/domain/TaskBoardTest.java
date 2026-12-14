package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.domain.report.Report;
import com.codurance.training.tasks.domain.report.Section;
import com.codurance.training.tasks.domain.report.TaskLine;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class TaskBoardTest {
    private static final ProjectName SECRETS = new ProjectName("secrets");

    private TaskBoard board;

    @Before
    public void setUp() {
        board = new TaskBoard(new SequentialTaskIdGenerator());
        board.addProject(SECRETS);
    }

    @Test
    public void addsTasksWithGeneratedIds() {
        board.addTask(SECRETS, new Description("Eat more donuts."));

        assertThat(board.view(new ByProjectView()), is(new Report(List.of(
                new Section("secrets", List.of(new TaskLine(false, "1", "Eat more donuts.")))))));
    }

    @Test
    public void checksAndUnchecksTasks() {
        board.addTask(SECRETS, new Description("a"));
        board.addTask(SECRETS, new Description("b"));

        board.check(new TaskId("1"));
        board.check(new TaskId("2"));
        board.uncheck(new TaskId("2"));

        assertThat(board.view(new ByProjectView()), is(new Report(List.of(
                new Section("secrets", List.of(
                        new TaskLine(true, "1", "a"),
                        new TaskLine(false, "2", "b")))))));
    }

    @Test(expected = TaskNotFound.class)
    public void cannotAssignADeadlineToAnUnknownTask() {
        board.assignDeadline(new TaskId("7"), new Deadline(java.time.LocalDate.of(2026, 12, 24)));
    }

    @Test(expected = ProjectNotFound.class)
    public void cannotAddTasksToUnknownProjects() {
        board.addTask(new ProjectName("nowhere"), new Description("a"));
    }

    @Test(expected = TaskNotFound.class)
    public void cannotCheckUnknownTasks() {
        board.check(new TaskId("99"));
    }
}
