package ar.edu.itba.paw.models.db;

import javax.persistence.*;

@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "categories_id_seq")
    private int id;

    @Column(nullable = false, unique = true, length = 30)
    private String name;

    @Column(nullable = false, length = 30)
    private String iconName;

    /* default */ protected Category() {
    }

    public Category(final String name, final String iconName) {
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

