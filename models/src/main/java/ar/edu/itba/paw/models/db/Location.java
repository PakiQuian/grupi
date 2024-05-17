package ar.edu.itba.paw.models.db;

public class Location {

    private final int id;
    private final String name;

    public Location(final int id, final String name) {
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
        return (this == o) || (o instanceof Location c && id == c.id);
    }

}

