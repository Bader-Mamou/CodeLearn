package model;

import java.util.List;

/** A multiple-choice question used by the test page. */
public record TestQuestion(int level, String prompt, String hint, List<String> options,
                           int correctIndex) {

    public TestQuestion {
        options = List.copyOf(options);
    }
}
