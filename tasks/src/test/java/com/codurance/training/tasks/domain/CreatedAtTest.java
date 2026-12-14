package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.lessThan;

public class CreatedAtTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 14);

    @Test
    public void ordersChronologically() {
        assertThat(new CreatedAt(DAY).compareTo(new CreatedAt(DAY.plusDays(1))), lessThan(0));
    }

    @Test
    public void isAValueObject() {
        assertThat(new CreatedAt(DAY), is(new CreatedAt(LocalDate.parse("2026-12-14"))));
        assertThat(new CreatedAt(DAY).toString(), is("2026-12-14"));
    }

    @Test(expected = DomainException.class)
    public void requiresADate() {
        new CreatedAt(null);
    }
}
