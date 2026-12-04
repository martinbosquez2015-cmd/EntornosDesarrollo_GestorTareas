package com.codurance.training.tasks;

import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.TaskBook;
import com.codurance.training.tasks.domain.TaskDescription;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.domain.TodayProvider;
import com.codurance.training.tasks.infrastructure.ConsolePresenter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.Objects;

public final class TaskList {
    private static final String QUIT = "quit";

    private final BufferedReader in;
    private final PrintWriter out;
    private final ConsolePresenter presenter;
    private final TaskBook taskBook;
    private final TodayProvider todayProvider;

    public static void main(String[] args) throws Exception {
        new TaskList().run();
    }

    public TaskList() {
        this(TodayProvider.systemDefault());
    }

    TaskList(TodayProvider todayProvider) {
        this.in = new BufferedReader(new InputStreamReader(System.in));
        this.out = new PrintWriter(System.out);
        this.presenter = new ConsolePresenter(out);
        this.taskBook = new TaskBook(presenter);
        this.todayProvider = Objects.requireNonNull(todayProvider);
    }
    private TaskId parseTaskId(String rawId) {
        try {
            return TaskId.from(rawId);
        } catch (IllegalArgumentException ex) {
            presenter.showInvalidTaskId(rawId);
            return null;
        }
    }

    public void run() {
        while (true) {
            out.print("> ");
            out.flush();
            String command;
            try {
                command = in.readLine();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            if (command.equals(QUIT)) {
                break;
            }
            execute(command);
        }
    }

    private void execute(String commandLine) {
        String[] commandRest = commandLine.split(" ", 2);
        String command = commandRest[0];
        switch (command) {
            case "show":
                taskBook.showAll(presenter);
                break;
            case "add":
                add(commandRest[1]);
                break;
            case "check":
                taskBook.check(TaskId.from(commandRest[1]));
                break;
            case "uncheck":
                taskBook.uncheck(TaskId.from(commandRest[1]));
                break;
            case "deadline":
                assignDeadline(commandRest[1]);
                break;
            case "help":
                presenter.showHelp();
                break;

            case "today":
                taskBook.showToday(todayProvider, presenter);
                break;
            default:
                presenter.showUnknownCommand(command);
                break;
        }
    }

    private void add(String commandLine) {
        String[] subcommandRest = commandLine.split(" ", 2);
        String subcommand = subcommandRest[0];
        if (subcommand.equals("project")) {
            taskBook.addProject(ProjectName.from(subcommandRest[1]));
        } else if (subcommand.equals("task")) {
            String[] projectAndRest = subcommandRest[1].split(" ", 2);
            ProjectName projectName = ProjectName.from(projectAndRest[0]);
            String remainder = projectAndRest[1].trim();
            String[] maybeIdAndDesc = remainder.split("\\s+", 2);

            if (maybeIdAndDesc.length == 2 && maybeIdAndDesc[0].matches("[A-Za-z0-9]+")) {
                taskBook.addTask(
                        projectName,
                        TaskId.from(maybeIdAndDesc[0]),
                        TaskDescription.from(maybeIdAndDesc[1])
                );
            } else {
                taskBook.addTask(projectName, TaskDescription.from(remainder));
            }
        }
    }

    private void assignDeadline(String argsLine) {
        String[] parts = argsLine.trim().split("\\s+", 2);
        TaskId id = TaskId.from(parts[0]);
        Deadline deadline = Deadline.fromIsoDate(parts[1]);
        taskBook.assignDeadline(id, deadline);
    }
}