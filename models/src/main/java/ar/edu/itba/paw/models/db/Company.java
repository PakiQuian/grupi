package ar.edu.itba.paw.models.db;

import javax.persistence.*;

@Entity
@Table(name = "companies")
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "companies_id_seq")
    @SequenceGenerator(name = "companies_id_seq", sequenceName = "companies_id_seq", allocationSize = 1)
    private int id;

    @Column(nullable = false, unique = true, length = 30)
    private String name;

    @Column(nullable = false, length = 100)
    private String address;

    @Column(nullable = false, length = 30)
    private String email;

    @Column(nullable = false, length = 15)
    private String phone;

    @Column(nullable = false)
    private final boolean active;

    @Column
    private final Integer imageId;

    public Company(final String name, final String address, final String email, final String phone, final boolean active, final Integer imageId) {
        this.name = name;
        this.address = address;
        this.email = email;
        this.phone = phone;
        this.active = active;
        this.imageId= imageId;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public Integer getImageId() { return imageId;}

    public boolean isActive() {
        return active;
    }

    @Override
    public boolean equals(Object o) {
        return (this == o) || (o instanceof Company c && id == c.id);
    }

}