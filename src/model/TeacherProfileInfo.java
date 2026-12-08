package model;

import java.util.List;

/** Everything the teacher profile page needs to render itself. */
public record TeacherProfileInfo(String name, String username, List<String> languages,
                                 int students) {

    public TeacherProfileInfo {
        languages = List.copyOf(languages);
    }
}
