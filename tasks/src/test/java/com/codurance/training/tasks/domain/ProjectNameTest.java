package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class ProjectNameTest {
    @Test
    public void isAValueObject() {
        assertThat(new ProjectName("secrets"), is(new ProjectName("secrets")));
    }

    @Test(expected = DomainException.class)
    public void cannotBeEmpty() {
        new ProjectName("");
    }
}
