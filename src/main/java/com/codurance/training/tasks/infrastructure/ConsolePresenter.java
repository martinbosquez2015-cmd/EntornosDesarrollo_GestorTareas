package com.codurance.training.tasks.infrastructure;

import com.codurance.training.tasks.domain.Deadline;
import com.codurance.training.tasks.domain.Project;
import com.codurance.training.tasks.domain.ProjectName;
import com.codurance.training.tasks.domain.TaskBook;
import com.codurance.training.tasks.domain.TaskDescription;
import com.codurance.training.tasks.domain.TaskId;
import com.codurance.training.tasks.domain.TaskViewStrategy;

import java.io.PrintWriter;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

public final class ConsolePresenter
        implements Project.ProjectRenderer,
        Project.TodayTaskRenderer,
        TaskBook.TaskFeedback,
        TaskViewStrategy.ViewRenderer {
    private final PrintWriter out;

    public ConsolePresenter(PrintWriter out) {
        this.out = Objects.requireNonNull(out);
    }

    @Override
    public void renderProjectHeader(ProjectName name) {
        name.writeTo(out::println);
    }

    @Override
    public void renderTask(TaskId id, TaskDescription description, boolean done, Deadline deadline) {
        AtomicReference<String> rawId = new AtomicReference<>();
        AtomicReference<String> rawDescription = new AtomicReference<>();
        id.writeTo(rawId::set);
        description.writeTo(rawDescription::set);

        if (deadline == null) {
            out.printf("    [%c] %s: %s%n", (done ? 'x' : ' '), rawId.get(), rawDescription.get());
        } else {
            AtomicReference<String> rawDeadline = new AtomicReference<>();
            deadline.writeTo(rawDeadline::set);
            out.printf("    [%c] %s: %s (deadline: %s)%n",
                    (done ? 'x' : ' '), rawId.get(), rawDescription.get(), rawDeadline.get());
        }
    }

    @Override
    public void renderProjectFooter() {
        out.println();
    }

    @Override
    public void projectNotFound(ProjectName projectName) {
        AtomicReference<String> rawName = new AtomicReference<>();
        projectName.writeTo(rawName::set);
        out.printf("Could not find a project with the name \"%s\".", rawName.get());
        out.println();
    }

    @Override
    public void taskNotFound(TaskId taskId) {
        AtomicReference<String> rawId = new AtomicReference<>();
        taskId.writeTo(rawId::set);
        out.printf("Could not find a task with an ID of %s.", rawId.get());
        out.println();
    }

    @Override
    public void duplicateTaskId(TaskId taskId) {
        AtomicReference<String> rawId = new AtomicReference<>();
        taskId.writeTo(rawId::set);
        out.printf("A task with ID %s already exists.", rawId.get());
        out.println();
    }

    @Override
    public void renderTodayTask(ProjectName projectName, TaskId id, TaskDescription description, Deadline deadline) {
        AtomicReference<String> rawProject = new AtomicReference<>();
        AtomicReference<String> rawId = new AtomicReference<>();
        AtomicReference<String> rawDescription = new AtomicReference<>();
        projectName.writeTo(rawProject::set);
        id.writeTo(rawId::set);
        description.writeTo(rawDescription::set);

        out.printf("[%s] %s: %s%n", rawProject.get(), rawId.get(), rawDescription.get());
    }

    @Override
    public void renderGroupHeader(String groupTitle) {
        out.println(groupTitle);
    }

    @Override
    public void renderEntry(ProjectName projectName, TaskId id, TaskDescription description, boolean done, Deadline deadline) {
        AtomicReference<String> rawProject = new AtomicReference<>();
        AtomicReference<String> rawId = new AtomicReference<>();
        AtomicReference<String> rawDescription = new AtomicReference<>();
        projectName.writeTo(rawProject::set);
        id.writeTo(rawId::set);
        description.writeTo(rawDescription::set);

        if (deadline == null) {
            out.printf("    [%c] %s: %s (%s)%n",
                    (done ? 'x' : ' '), rawId.get(), rawDescription.get(), rawProject.get());
        } else {
            AtomicReference<String> rawDeadline = new AtomicReference<>();
            deadline.writeTo(rawDeadline::set);
            out.printf("    [%c] %s: %s (%s, deadline: %s)%n",
                    (done ? 'x' : ' '), rawId.get(), rawDescription.get(), rawProject.get(), rawDeadline.get());
        }
    }

    @Override
    public void renderGroupFooter() {
        out.println();
    }

    public void showInvalidTaskId(String rawId) {
        out.printf("Invalid task ID \"%s\": must be alphanumeric with no spaces or special characters.", rawId);
        out.println();
    }

    public void showHelp() {
        out.println("Commands:");
        out.println("  show");
        out.println("  add project <project name>");
        out.println("  add task <project name> [id:<task ID>] <task description>");
        out.println("  check <task ID>");
        out.println("  uncheck <task ID>");
        out.println("  deadline <task ID> <date>");
        out.println("  today");
        out.println("  delete <task ID>");
        out.println("  view by project");
        out.println("  view by date");
        out.println("  view by deadline");
        out.println();
    }

    public void showUnknownCommand(String command) {
        out.printf("I don't know what the command \"%s\" is.", command);
        out.println();
    }
}