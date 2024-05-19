package ar.edu.itba.paw.models.db;

import javax.persistence.*;

@Entity
@Table(name = "locations")
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "locations_id_seq")
    @SequenceGenerator(name = "locations_id_seq", sequenceName = "locations_id_seq", allocationSize = 1)
    private int id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    /* default */ protected Location() {
    }

    public Location(final String name) {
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

