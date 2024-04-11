package ar.edu.itba.paw.models;

public class Category {

    private final long id;
    private final String name;

    public Category(final long id, final String name) {
        this.id = id;
        this.name = name;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}

