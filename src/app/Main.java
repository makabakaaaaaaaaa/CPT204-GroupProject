package app;

import model.CandidateLocation;

/**
 * Entry point that runs Task A and Task B workflows.
 */
public class Main {
    public static void main(String[] args) {
        TaskARunner.run();
        TaskBRunner.run();
    }
}
