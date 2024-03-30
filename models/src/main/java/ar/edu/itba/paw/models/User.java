package ar.edu.itba.paw.models;

public class User {

    private final long id;
    private final String username;

    public User(long id, String username) {
        this.id = id;
        this.username = username;
    }

    public long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public String toString() {
        return String.format("(%d) Usuario: %s", id, username);
    }
}
