package model;

/** Login model: in-memory authentication. */
public final class LoginModel {

    private final AppState state;

    public LoginModel(AppState state) {
        this.state = state;
    }

    /** Returns a session when the credentials are valid, whatever the role. */
    public Session authenticate(String username, String password) {
        return state.authenticate(username, password);
    }
}
