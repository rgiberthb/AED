package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class TaskIdTest {

    @Test
    public void acceptsAlphanumeric() {
        TaskId id = new TaskId("abc123");
        assertThat(id.asString(), is("abc123"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsSpaces() {
        new TaskId("ab c");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsSpecialChars() {
        new TaskId("ab-c");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsEmpty() {
        new TaskId("");
    }
}
