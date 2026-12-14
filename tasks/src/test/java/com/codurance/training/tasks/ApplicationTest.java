package com.codurance.training.tasks;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.io.StringReader;
import java.time.LocalDate;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;

public final class ApplicationTest {
    private static final String NL = System.lineSeparator();
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 14);

    private LocalDate today = TODAY;

    private String runCommands(String... commands) {
        StringBuilder input = new StringBuilder();
        for (String cmd : commands) {
            input.append(cmd).append("\n");
        }
        input.append("quit\n");

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        PrintWriter out = new PrintWriter(outputStream, true);
        BufferedReader in = new BufferedReader(new StringReader(input.toString()));

        new TaskList(in, out, () -> today).run();

        return outputStream.toString();
    }

    @Test
    public void canAddProjectAndTaskAndViewByProject() {
        String output = runCommands(
                "add project secrets",
                "add task secrets Eat more lunch",
                "view by project"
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
                "view by project"
        );
        assertThat(output, containsString("[x] 1: Eat more lunch"));
    }

    @Test
    public void showsEveryProjectInInsertionOrderWithSequentialIds() {
        String output = runCommands(
                "add project secrets",
                "add task secrets Eat more donuts.",
                "add task secrets Destroy all humans.",
                "add project training",
                "add task training Four Elements of Simple Design",
                "add task training SOLID",
                "check 1",
                "check 3",
                "uncheck 3",
                "view by project"
        );
        assertThat(output, containsString(
                "secrets" + NL +
                "    [x] 1: Eat more donuts." + NL +
                "    [ ] 2: Destroy all humans." + NL +
                NL +
                "training" + NL +
                "    [ ] 3: Four Elements of Simple Design" + NL +
                "    [ ] 4: SOLID" + NL +
                NL));
    }

    @Test
    public void emptyProjectsAreShownToo() {
        String output = runCommands("add project empty", "view by project");
        assertThat(output, is("> > empty" + NL + NL + "> "));
    }

    @Test
    public void reportsUnknownProject() {
        String output = runCommands("add task nowhere Do something");
        assertThat(output, containsString("Could not find a project with the name \"nowhere\"." + NL));
    }

    @Test
    public void failedTaskCreationDoesNotConsumeAnId() {
        String output = runCommands(
                "add task nowhere Do something",
                "add project p",
                "add task p First",
                "view by project"
        );
        assertThat(output, containsString("[ ] 1: First"));
    }

    @Test
    public void reportsUnknownTask() {
        String output = runCommands("check 42");
        assertThat(output, containsString("Could not find a task with an ID of 42." + NL));
    }

    @Test
    public void reportsUnknownCommand() {
        String output = runCommands("fly");
        assertThat(output, containsString("I don't know what the command \"fly\" is." + NL));
    }

    @Test
    public void helpListsCommands() {
        String output = runCommands("help");
        assertThat(output, containsString("Commands:"));
        assertThat(output, containsString("  add project <project name>"));
        assertThat(output, containsString("  check <task ID>"));
    }

    @Test
    public void malformedCommandsShowTheirUsageInsteadOfCrashing() {
        String output = runCommands("add task", "check");
        assertThat(output, containsString("Usage: add task <project name> [--id <task ID>] <task description>" + NL));
        assertThat(output, containsString("Usage: check <task ID>" + NL));
    }

    @Test
    public void assigningADeadlineToAnExistingTaskIsSilent() {
        String output = runCommands(
                "add project p",
                "add task p Write report",
                "deadline 1 2026-12-24"
        );
        assertThat(output, is("> > > > "));
    }

    @Test
    public void deadlineRejectsUnknownTasksAndMalformedDates() {
        String output = runCommands(
                "add project p",
                "add task p Write report",
                "deadline 9 2026-12-24",
                "deadline 1 24/12/2026",
                "deadline 1"
        );
        assertThat(output, containsString("Could not find a task with an ID of 9." + NL));
        assertThat(output, containsString("Invalid date \"24/12/2026\": use the format yyyy-mm-dd." + NL));
        assertThat(output, containsString("Usage: deadline <task ID> <date>" + NL));
    }

    @Test
    public void todayListsPendingTasksDueTodayGroupedByProject() {
        String output = runCommands(
                "add project secrets",
                "add task secrets Due today",
                "add task secrets Due tomorrow",
                "add task secrets Done today",
                "add task secrets No deadline",
                "add project training",
                "add task training Also due today",
                "add project empty",
                "deadline 1 2026-12-14",
                "deadline 2 2026-12-15",
                "deadline 3 2026-12-14",
                "check 3",
                "deadline 5 2026-12-14",
                "today"
        );
        assertThat(output, containsString(
                "> secrets" + NL +
                "    [ ] 1: Due today" + NL +
                NL +
                "training" + NL +
                "    [ ] 5: Also due today" + NL +
                NL +
                "> "));
    }

    @Test
    public void todayDependsOnTheCurrentDate() {
        today = TODAY.plusDays(1);
        String output = runCommands(
                "add project p",
                "add task p Tomorrow's task",
                "deadline 1 2026-12-15",
                "today"
        );
        assertThat(output, containsString("[ ] 1: Tomorrow's task"));
    }

    @Test
    public void tasksCanHaveCustomAlphanumericIdsUsableByEveryCommand() {
        String output = runCommands(
                "add project home",
                "add task home --id groceries Buy milk and eggs",
                "add task home Clean the kitchen",
                "check groceries",
                "deadline groceries 2026-12-14",
                "uncheck groceries",
                "view by project",
                "today"
        );
        assertThat(output, containsString(
                "home" + NL +
                "    [ ] groceries: Buy milk and eggs" + NL +
                "    [ ] 1: Clean the kitchen" + NL));
        assertThat(output, containsString(
                "> home" + NL + "    [ ] groceries: Buy milk and eggs" + NL + NL + "> "));
    }

    @Test
    public void customIdsCannotContainSpecialCharactersOrBeRepeated() {
        String output = runCommands(
                "add project home",
                "add task home --id buy-milk Buy milk",
                "add task home --id milk Buy milk",
                "add task home --id milk Buy more milk",
                "check buy-milk",
                "view by project"
        );
        assertThat(output, containsString("Invalid task ID \"buy-milk\": only letters and digits are allowed." + NL));
        assertThat(output, containsString("A task with an ID of milk already exists." + NL));
        assertThat(output, containsString("home" + NL + "    [ ] milk: Buy milk" + NL + NL));
    }

    @Test
    public void generatedIdsNeverCollideWithCustomOnes() {
        String output = runCommands(
                "add project p",
                "add task p --id 1 Custom",
                "add task p Generated",
                "view by project"
        );
        assertThat(output, containsString("    [ ] 1: Custom" + NL + "    [ ] 2: Generated" + NL));
    }

    @Test
    public void deleteRemovesATaskPermanently() {
        String output = runCommands(
                "add project p",
                "add task p First",
                "add task p --id second Second",
                "delete second",
                "check second",
                "delete second",
                "view by project"
        );
        assertThat(output, containsString("Could not find a task with an ID of second." + NL));
        assertThat(output, containsString("p" + NL + "    [ ] 1: First" + NL + NL));
        assertThat(output, not(containsString("[ ] second: Second")));
    }

    @Test
    public void deletedIdsCanBeReused() {
        String output = runCommands(
                "add project p",
                "add task p --id x Old",
                "delete x",
                "add task p --id x New",
                "view by project"
        );
        assertThat(output, containsString("    [ ] x: New" + NL));
        assertThat(output, not(containsString("already exists")));
    }

    @Test
    public void showHasBeenReplacedByViewByProject() {
        String output = runCommands("add project p", "show");
        assertThat(output, containsString("I don't know what the command \"show\" is." + NL));
    }

    @Test
    public void viewByDateGroupsTasksByCreationDate() {
        String output = runCommands(
                "add project a",
                "add task a First",
                "add project b",
                "add task b Second",
                "check 2",
                "view by date"
        );
        assertThat(output, containsString(
                "> 2026-12-14" + NL +
                "    [ ] 1: First" + NL +
                "    [x] 2: Second" + NL +
                NL +
                "> "));
    }

    @Test
    public void viewByDeadlineSortsByDeadlineAndLeavesTasksWithoutOneForTheEnd() {
        String output = runCommands(
                "add project a",
                "add task a Christmas",
                "add task a Someday",
                "add project b",
                "add task b Tomorrow",
                "add task b Also Christmas",
                "deadline 1 2026-12-25",
                "deadline 3 2026-12-15",
                "deadline 4 2026-12-25",
                "view by deadline"
        );
        assertThat(output, containsString(
                "> 2026-12-15" + NL +
                "    [ ] 3: Tomorrow" + NL +
                NL +
                "2026-12-25" + NL +
                "    [ ] 1: Christmas" + NL +
                "    [ ] 4: Also Christmas" + NL +
                NL +
                "No deadline" + NL +
                "    [ ] 2: Someday" + NL +
                NL +
                "> "));
    }

    @Test
    public void unknownViewsShowTheUsage() {
        String output = runCommands("view by colour", "view");
        assertThat(output, containsString(
                "Usage: view by project | view by date | view by deadline" + NL +
                "> Usage: view by project | view by date | view by deadline" + NL));
    }

    @Test
    public void addingAnExistingProjectIsRejectedAndKeepsItsTasks() {
        String output = runCommands(
                "add project p",
                "add task p Important",
                "add project p",
                "view by project"
        );
        assertThat(output, containsString("A project with the name \"p\" already exists." + NL));
        assertThat(output, containsString("p" + NL + "    [ ] 1: Important" + NL + NL));
    }

    @Test
    public void quitEndsTheSession() {
        String output = runCommands();
        assertThat(output, is("> "));
        assertThat(output, not(containsString("Could not")));
    }
}
