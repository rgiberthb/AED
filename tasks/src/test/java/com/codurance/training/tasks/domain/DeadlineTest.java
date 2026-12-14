package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.lessThan;

public class DeadlineTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 14);

    @Test
    public void knowsWhetherItFallsOnAGivenDay() {
        assertThat(new Deadline(DAY).falls(DAY), is(true));
        assertThat(new Deadline(DAY).falls(DAY.plusDays(1)), is(false));
        assertThat(Deadline.none().falls(DAY), is(false));
    }

    @Test
    public void earlierDeadlinesComeFirstAndMissingOnesLast() {
        assertThat(new Deadline(DAY).compareTo(new Deadline(DAY.plusDays(1))), lessThan(0));
        assertThat(new Deadline(DAY).compareTo(Deadline.none()), lessThan(0));
        assertThat(Deadline.none().compareTo(new Deadline(DAY)), greaterThan(0));
        assertThat(Deadline.none().compareTo(Deadline.none()), is(0));
    }

    @Test
    public void isAValueObject() {
        assertThat(new Deadline(DAY), is(new Deadline(LocalDate.parse("2026-12-14"))));
        assertThat(new Deadline(DAY).toString(), is("2026-12-14"));
    }

    @Test(expected = DomainException.class)
    public void requiresADate() {
        new Deadline(null);
    }
}
