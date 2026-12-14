package com.codurance.training.tasks;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.io.StringReader;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public final class ApplicationTest {

    private String runCommands(String... commands) {
        StringBuilder input = new StringBuilder();
        for (String cmd : commands) {
            input.append(cmd).append("\n");
        }
        input.append("quit\n");

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintWriter out = new PrintWriter(outputStream, true);
        BufferedReader in = new BufferedReader(new StringReader(input.toString()));

        TaskList taskList = new TaskList(in, out);
        taskList.run();

        return outputStream.toString();
    }

    @Test
    public void canAddProjectAndTaskAndShow() {
        String output = runCommands(
                "add project secrets",
                "add task secrets Eat more lunch",
                "show"
        );
        assertThat(output, containsString("secrets"));
        assertThat(output, containsString("1: Eat more lunch"));
    }

    @Test
    public void canCheckATask() {
        String output = runCommands(
                "add project secrets",
                "add task secrets Eat more lunch",
                "check 1",
                "show"
        );
        assertThat(output, containsString("[x] 1: Eat more lunch"));
    }
}