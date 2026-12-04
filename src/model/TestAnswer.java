package model;

import java.util.List;

/** One question reviewed after a test submission. */
public record TestAnswer(int index, String prompt, List<String> options,
                         int selectedIndex, int correctIndex) {

    public TestAnswer {
        options = List.copyOf(options);
    }

    /** True when the student picked the right option. */
    public boolean correct() {
        return selectedIndex == correctIndex;
    }

    /** True when the student picked an option at all. */
    public boolean answered() {
        return selectedIndex >= 0 && selectedIndex < options.size();
    }

    public String selectedText() {
        return answered() ? options.get(selectedIndex) : null;
    }

    public String correctText() {
        return correctIndex >= 0 && correctIndex < options.size()
                ? options.get(correctIndex) : "";
    }
}
