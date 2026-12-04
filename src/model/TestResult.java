package model;

import java.util.List;

/** Result of submitting a multiple-choice test. */
public record TestResult(boolean correct, int score, String message,
                         List<TestAnswer> answers) {

    public TestResult {
        answers = answers == null ? List.of() : List.copyOf(answers);
    }

    public TestResult(boolean correct, int score, String message) {
        this(correct, score, message, List.of());
    }
}
