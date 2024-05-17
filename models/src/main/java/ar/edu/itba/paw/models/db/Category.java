package ar.edu.itba.paw.models.db;

public class Category {

    private final int id;
    private final String name;
    private final String iconName;

    public Category(final int id, final String name, final String iconName) {
        this.id = id;
        this.name = name;
        this.iconName = iconName;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getIconName() {
        return iconName;
    }

    @Override
    public boolean equals(Object o) {
        return (this == o) || (o instanceof Category c && id == c.id);
    }

}

