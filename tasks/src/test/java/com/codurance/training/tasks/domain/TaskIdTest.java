package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

public class TaskIdTest {
    @Test
    public void acceptsAlphanumeric() {
        assertThat(new TaskId("abc123").toString(), is("abc123"));
    }

    @Test
    public void isAValueObject() {
        assertThat(new TaskId("a1"), is(new TaskId("a1")));
        assertThat(new TaskId("a1").hashCode(), is(new TaskId("a1").hashCode()));
        assertThat(new TaskId("a1"), is(not(new TaskId("A1"))));
    }

    @Test(expected = DomainException.class)
    public void rejectsSpaces() {
        new TaskId("ab c");
    }

    @Test(expected = DomainException.class)
    public void rejectsSpecialChars() {
        new TaskId("ab-c");
    }

    @Test(expected = DomainException.class)
    public void rejectsNonAsciiLetters() {
        new TaskId("tarea_ñ");
    }

    @Test(expected = DomainException.class)
    public void rejectsEmpty() {
        new TaskId("");
    }
}
