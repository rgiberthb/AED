package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class SequentialTaskIdGeneratorTest {
    @Test
    public void generatesConsecutiveNumbersStartingAtOne() {
        SequentialTaskIdGenerator ids = new SequentialTaskIdGenerator();
        assertThat(ids.next(), is(new TaskId("1")));
        assertThat(ids.next(), is(new TaskId("2")));
    }
}
