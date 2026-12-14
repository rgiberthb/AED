package com.codurance.training.tasks.domain;

import com.codurance.training.tasks.domain.report.TaskLine;
import java.time.LocalDate;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class TaskTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 14);

    private Task task;

    @Before
    public void setUp() {
        task = new Task(new TaskId("t1"), new Description("Write tests"), new CreatedAt(DAY));
    }

    @Test
    public void startsPendingAndWithoutDeadline() {
        assertThat(task.toLine(), is(new TaskLine(false, "t1", "Write tests")));
        assertThat(task.deadline(), is(Deadline.none()));
    }

    @Test
    public void canBeCheckedAndUnchecked() {
        task.check();
        assertThat(task.toLine().done(), is(true));

        task.uncheck();
        assertThat(task.toLine().done(), is(false));
    }

    @Test
    public void isIdentifiedByItsId() {
        assertThat(task.isIdentifiedBy(new TaskId("t1")), is(true));
        assertThat(task.isIdentifiedBy(new TaskId("t2")), is(false));
    }

    @Test
    public void isPendingAndDueOnlyOnTheDayOfItsDeadline() {
        assertThat(task.isPendingAndDueOn(DAY), is(false));

        task.assignDeadline(new Deadline(DAY));

        assertThat(task.isPendingAndDueOn(DAY), is(true));
        assertThat(task.isPendingAndDueOn(DAY.plusDays(1)), is(false));
    }

    @Test
    public void isNoLongerPendingOnceChecked() {
        task.assignDeadline(new Deadline(DAY));
        task.check();

        assertThat(task.isPendingAndDueOn(DAY), is(false));
    }

    @Test
    public void remembersWhenItWasCreated() {
        assertThat(task.createdAt(), is(new CreatedAt(DAY)));
    }
}
