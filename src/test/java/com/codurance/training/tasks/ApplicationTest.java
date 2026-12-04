package com.codurance.training.tasks;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;

import static java.lang.System.lineSeparator;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class ApplicationTest {
    private InputStream originalIn;
    private PrintStream originalOut;

    private PipedOutputStream inPipeWriterSide;
    private PrintWriter inWriter;
    private PipedOutputStream outPipeWriterSide;
    private BufferedReader outReader;
    private Thread runnerThread;

    @Before
    public void setUp() throws IOException {
        originalIn = System.in;
        originalOut = System.out;

        PipedInputStream inPipeReaderSide = new PipedInputStream();
        inPipeWriterSide = new PipedOutputStream(inPipeReaderSide);
        inWriter = new PrintWriter(inPipeWriterSide, true);

        outPipeWriterSide = new PipedOutputStream();
        PipedInputStream outPipeReaderSide = new PipedInputStream(outPipeWriterSide);
        outReader = new BufferedReader(new InputStreamReader(outPipeReaderSide));

        System.setIn(inPipeReaderSide);
        System.setOut(new PrintStream(outPipeWriterSide, true));

        runnerThread = new Thread(() -> {
            try {
                new TaskList().run();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        runnerThread.start();
    }

    @After
    public void tearDown() throws Exception {
        inWriter.println("quit");
        runnerThread.join(2000);
        inWriter.close();
        outReader.close();
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    @Test
    public void add_project_and_task_and_show() throws IOException {
        assertPrompt();

        sendCommand("add project secrets");
        assertPrompt();

        sendCommand("add task secrets Eat more donuts.");
        assertPrompt();

        sendCommand("add project training");
        assertPrompt();

        sendCommand("add task training Four Elements of Simple Design");
        assertPrompt();
        sendCommand("add task training SOLID");
        assertPrompt();
        sendCommand("add task training Coupling and Cohesion");
        assertPrompt();
        sendCommand("add task training Primitive Obsession");
        assertPrompt();

        sendCommand("check 1");
        assertPrompt();
        sendCommand("check 3");
        assertPrompt();
        sendCommand("check 4");
        assertPrompt();

        sendCommand("show");
        assertThat(outReader.readLine(), is("secrets"));
        assertThat(outReader.readLine(), is("    [x] 1: Eat more donuts."));
        assertThat(outReader.readLine(), is(""));
        assertThat(outReader.readLine(), is("training"));
        assertThat(outReader.readLine(), is("    [ ] 2: Four Elements of Simple Design"));
        assertThat(outReader.readLine(), is("    [x] 3: SOLID"));
        assertThat(outReader.readLine(), is("    [x] 4: Coupling and Cohesion"));
        assertThat(outReader.readLine(), is("    [ ] 5: Primitive Obsession"));
        assertThat(outReader.readLine(), is(""));
        assertPrompt();

        sendCommand("uncheck 3");
        assertPrompt();

        sendCommand("show");
        assertThat(outReader.readLine(), is("secrets"));
        assertThat(outReader.readLine(), is("    [x] 1: Eat more donuts."));
        assertThat(outReader.readLine(), is(""));
        assertThat(outReader.readLine(), is("training"));
        assertThat(outReader.readLine(), is("    [ ] 2: Four Elements of Simple Design"));
        assertThat(outReader.readLine(), is("    [ ] 3: SOLID"));
        assertThat(outReader.readLine(), is("    [x] 4: Coupling and Cohesion"));
        assertThat(outReader.readLine(), is("    [ ] 5: Primitive Obsession"));
        assertThat(outReader.readLine(), is(""));
        assertPrompt();
    }

    @Test
    public void shows_error_when_adding_task_to_unknown_project() throws IOException {
        assertPrompt();

        sendCommand("add task unknown_project Some task");
        assertThat(
                outReader.readLine(),
                is("Could not find a project with the name \"unknown_project\".")
        );
        assertPrompt();
    }

    @Test
    public void shows_error_when_checking_unknown_task_id() throws IOException {
        assertPrompt();

        sendCommand("check 999");
        assertThat(
                outReader.readLine(),
                is("Could not find a task with an ID of 999.")
        );
        assertPrompt();
    }

    @Test
    public void shows_error_for_unknown_command() throws IOException {
        assertPrompt();

        sendCommand("invalid_cmd");
        assertThat(
                outReader.readLine(),
                is("I don't know what the command \"invalid_cmd\" is.")
        );
        assertPrompt();
    }

    @Test
    public void displays_help() throws IOException {
        assertPrompt();

        sendCommand("help");
        assertThat(outReader.readLine(), is("Commands:"));
        assertThat(outReader.readLine(), is("  show"));
        assertThat(outReader.readLine(), is("  add project <project name>"));
        assertThat(outReader.readLine(), is("  add task <project name> [id:<task ID>] <task description>"));
        assertThat(outReader.readLine(), is("  check <task ID>"));
        assertThat(outReader.readLine(), is("  uncheck <task ID>"));
        assertThat(outReader.readLine(), is("  deadline <task ID> <date>"));
        assertThat(outReader.readLine(), is("  today"));
        assertThat(outReader.readLine(), is("  delete <task ID>"));
        assertThat(outReader.readLine(), is("  view by project"));
        assertThat(outReader.readLine(), is("  view by date"));
        assertThat(outReader.readLine(), is("  view by deadline"));
        assertThat(outReader.readLine(), is(""));
        assertPrompt();
    }

    private void sendCommand(String command) {
        inWriter.println(command);
    }

    private void assertPrompt() throws IOException {
        char[] buffer = new char[2];
        int read = outReader.read(buffer, 0, 2);
        assertThat(read, is(2));
        assertThat(new String(buffer), is("> "));
    }
    @Test
    public void assigns_deadline_to_task_and_shows_it() throws IOException {
        assertPrompt();

        sendCommand("add project work");
        assertPrompt();

        sendCommand("add task work Ship release");
        assertPrompt();

        sendCommand("deadline 1 2026-12-10");
        assertPrompt();

        sendCommand("show");
        assertThat(outReader.readLine(), is("work"));
        assertThat(outReader.readLine(), is("    [ ] 1: Ship release (deadline: 2026-12-10)"));
        assertThat(outReader.readLine(), is(""));
        assertPrompt();
    }
}