package com.codurance.training.tasks;

import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.TaskBook;
import com.codurance.training.tasks.domain.TaskDescription;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.domain.TodayProvider;
import com.codurance.training.tasks.domain.ViewByCreationDate;
import com.codurance.training.tasks.domain.ViewByDeadline;
import com.codurance.training.tasks.domain.ViewByProject;
import com.codurance.training.tasks.infrastructure.ConsolePresenter;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.Objects;
import java.util.function.Consumer;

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
        this.taskBook = new TaskBook(presenter, todayProvider);
        this.todayProvider = Objects.requireNonNull(todayProvider);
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
                withValidTaskId(commandRest[1], taskBook::check);
                break;
            case "uncheck":
                withValidTaskId(commandRest[1], taskBook::uncheck);
                break;
            case "deadline":
                assignDeadline(commandRest[1]);
                break;
            case "today":
                taskBook.showToday(todayProvider, presenter);
                break;
            case "delete":
                withValidTaskId(commandRest[1], taskBook::delete);
                break;
            case "view":
                view(commandRest[1]);
                break;
            case "help":
                presenter.showHelp();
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

            if (remainder.startsWith("id:")) {
                String[] idAndDesc = remainder.substring(3).split("\\s+", 2);
                if (idAndDesc.length < 2 || idAndDesc[1].trim().isEmpty()) {
                    presenter.showInvalidTaskId("");
                    return;
                }
                withValidTaskId(idAndDesc[0], validId ->
                        taskBook.addTask(projectName, validId, TaskDescription.from(idAndDesc[1])));
            } else {
                taskBook.addTask(projectName, TaskDescription.from(remainder));
            }
        }
    }

    private void assignDeadline(String argsLine) {
        String[] parts = argsLine.trim().split("\\s+", 2);
        withValidTaskId(parts[0], id -> {
            Deadline deadline = Deadline.fromIsoDate(parts[1]);
            taskBook.assignDeadline(id, deadline);
        });
    }

    private void view(String viewSpec) {
        String normalized = viewSpec.trim();
        if (normalized.equals("by project")) {
            taskBook.view(new ViewByProject(), presenter, presenter);
        } else if (normalized.equals("by date")) {
            taskBook.view(new ViewByCreationDate(), presenter, presenter);
        } else if (normalized.equals("by deadline")) {
            taskBook.view(new ViewByDeadline(), presenter, presenter);
        } else {
            presenter.showUnknownCommand("view " + normalized);
        }
    }

    private void withValidTaskId(String rawId, Consumer<TaskId> action) {
        try {
            TaskId id = TaskId.from(rawId);
            action.accept(id);
        } catch (IllegalArgumentException ex) {
            presenter.showInvalidTaskId(rawId);
        }
    }
}