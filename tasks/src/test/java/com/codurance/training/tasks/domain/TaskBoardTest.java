package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.domain.report.Report;
import com.codurance.training.tasks.domain.report.Section;
import com.codurance.training.tasks.domain.report.TaskLine;
import java.time.LocalDate;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class TaskBoardTest {
    private static final ProjectName SECRETS = new ProjectName("secrets");

    private static final LocalDate DAY = LocalDate.of(2026, 12, 14);

    private LocalDate today = DAY;
    private TaskBoard board;

    @Before
    public void setUp() {
        board = new TaskBoard(new SequentialTaskIdGenerator(), () -> today);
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

    @Test
    public void dueTodayViewOnlyShowsPendingTasksWhoseDeadlineIsToday() {
        LocalDate today = LocalDate.of(2026, 12, 14);
        board.addProject(new ProjectName("other"));
        board.addTask(SECRETS, new Description("today"));
        board.addTask(SECRETS, new Description("tomorrow"));
        board.addTask(SECRETS, new Description("done"));
        board.assignDeadline(new TaskId("1"), new Deadline(today));
        board.assignDeadline(new TaskId("2"), new Deadline(today.plusDays(1)));
        board.assignDeadline(new TaskId("3"), new Deadline(today));
        board.check(new TaskId("3"));

        assertThat(board.view(new DueTodayView(() -> today)), is(new Report(List.of(
                new Section("secrets", List.of(new TaskLine(false, "1", "today")))))));
    }

    @Test
    public void acceptsCustomIdsAndGeneratedIdsSkipThemWhenTaken() {
        board.addTask(SECRETS, new TaskId("1"), new Description("custom one"));
        board.addTask(SECRETS, new TaskId("groceries"), new Description("custom word"));
        board.addTask(SECRETS, new Description("generated"));

        assertThat(board.view(new ByProjectView()), is(new Report(List.of(
                new Section("secrets", List.of(
                        new TaskLine(false, "1", "custom one"),
                        new TaskLine(false, "groceries", "custom word"),
                        new TaskLine(false, "2", "generated")))))));
    }

    @Test(expected = DuplicateTaskId.class)
    public void rejectsRepeatedIds() {
        board.addTask(SECRETS, new Description("generated"));
        board.addTask(SECRETS, new TaskId("1"), new Description("clash"));
    }

    @Test
    public void deletesTasksForGood() {
        board.addTask(SECRETS, new Description("keep"));
        board.addTask(SECRETS, new Description("drop"));

        board.delete(new TaskId("2"));

        assertThat(board.view(new ByProjectView()), is(new Report(List.of(
                new Section("secrets", List.of(new TaskLine(false, "1", "keep")))))));
    }

    @Test(expected = TaskNotFound.class)
    public void cannotDeleteUnknownTasks() {
        board.delete(new TaskId("1"));
    }

    @Test
    public void byCreationDateViewGroupsTasksChronologically() {
        board.addProject(new ProjectName("other"));
        today = DAY.plusDays(2);
        board.addTask(SECRETS, new Description("later"));
        today = DAY;
        board.addTask(new ProjectName("other"), new Description("earlier"));
        board.addTask(SECRETS, new Description("same day"));

        assertThat(board.view(new ByCreationDateView()), is(new Report(List.of(
                new Section("2026-12-14", List.of(
                        new TaskLine(false, "3", "same day"),
                        new TaskLine(false, "2", "earlier"))),
                new Section("2026-12-16", List.of(new TaskLine(false, "1", "later")))))));
    }

    @Test
    public void byDeadlineViewSortsByDeadlineWithTasksWithoutDeadlineLast() {
        board.addTask(SECRETS, new Description("none"));
        board.addTask(SECRETS, new Description("late"));
        board.addTask(SECRETS, new Description("soon"));
        board.assignDeadline(new TaskId("2"), new Deadline(DAY.plusDays(9)));
        board.assignDeadline(new TaskId("3"), new Deadline(DAY));

        assertThat(board.view(new ByDeadlineView()), is(new Report(List.of(
                new Section("2026-12-14", List.of(new TaskLine(false, "3", "soon"))),
                new Section("2026-12-23", List.of(new TaskLine(false, "2", "late"))),
                new Section("No deadline", List.of(new TaskLine(false, "1", "none")))))));
    }

    @Test(expected = TaskNotFound.class)
    public void cannotAssignADeadlineToAnUnknownTask() {
        board.assignDeadline(new TaskId("7"), new Deadline(LocalDate.of(2026, 12, 24)));
    }

    @Test(expected = DuplicateProject.class)
    public void rejectsProjectsWithAnExistingName() {
        board.addProject(SECRETS);
    }

    @Test
    public void aRejectedDuplicateProjectKeepsTheOriginalTasks() {
        board.addTask(SECRETS, new Description("keep me"));
        try {
            board.addProject(SECRETS);
        } catch (DuplicateProject expected) {
        }

        assertThat(board.view(new ByProjectView()), is(new Report(List.of(
                new Section("secrets", List.of(new TaskLine(false, "1", "keep me")))))));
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
