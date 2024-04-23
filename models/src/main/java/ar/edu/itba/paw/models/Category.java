package ar.edu.itba.paw.models;

public class Category {

    private final int id;
    private final String name;

    public Category(final int id, final String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        return (this == o) || (o instanceof Category c && id == c.id);
    }

}

