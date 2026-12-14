package com.codurance.training.tasks.domain;

import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class DescriptionTest {
    @Test
    public void keepsTheTextAsWritten() {
        assertThat(new Description("Eat more donuts.").toString(), is("Eat more donuts."));
    }

    @Test(expected = DomainException.class)
    public void cannotBeBlank() {
        new Description("   ");
    }
}
