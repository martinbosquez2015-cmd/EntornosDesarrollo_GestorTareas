package com.codurance.training.tasks;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.*;

import static java.lang.System.lineSeparator;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class ApplicationTest {
    private PipedInputStream inPipe;
    private PrintWriter inWriter;
    private PipedOutputStream outPipe;
    private BufferedReader outReader;
    private Thread runnerThread;

    @Before
    public void setUp() throws IOException {
        inPipe = new PipedInputStream();
        inWriter = new PrintWriter(new PipedOutputStream(inPipe), true);
        outPipe = new PipedOutputStream();
        outReader = new BufferedReader(new InputStreamReader(new PipedInputStream(outPipe)));

        System.setIn(inPipe);
        System.setOut(new PrintStream(outPipe, true));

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
    }

    @Test
    public void add_project_and_task_and_show() throws IOException {
        assertThat(readPrompt(), is("> "));

        inWriter.println("add project secrets");
        assertThat(readPrompt(), is("> "));

        inWriter.println("add task secrets Eat more donuts.");
        assertThat(readPrompt(), is("> "));

        inWriter.println("show");
        assertThat(outReader.readLine(), is("secrets"));
        assertThat(outReader.readLine(), is("    [ ] 1: Eat more donuts."));
        assertThat(outReader.readLine(), is(""));
        assertThat(readPrompt(), is("> "));
    }

    private String readPrompt() throws IOException {
        char[] buffer = new char[2];
        int read = outReader.read(buffer, 0, 2);
        return read == -1 ? "" : new String(buffer, 0, read);
    }
}