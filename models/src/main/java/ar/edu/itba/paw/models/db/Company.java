package ar.edu.itba.paw.models.db;

import org.hibernate.annotations.Formula;

import javax.persistence.*;
import java.util.Set;

@Entity
@Table(name = "companies")
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "company_id_seq")
    @SequenceGenerator(name = "company_id_seq", sequenceName = "company_id_seq", allocationSize = 1)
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
    private boolean active;

    @Column(name = "image_id")
    private Integer imageId;

    @ManyToOne(optional = false)
    private User owner;

    @OneToMany(mappedBy = "company")
    private Set<Product> products;

    @Formula("(SELECT COALESCE(AVG(re.rating),5) FROM reviews re WHERE re.company_id = id)")
    private double averageRating;


    /* default */ protected Company() {
    }

    public Company(
            final String name,
            final String address,
            final String email,
            final String phone,
            final boolean active,
            final Integer imageId,
            final User owner
    ) {
        this.name = name;
        this.address = address;
        this.email = email;
        this.phone = phone;
        this.active = active;
        this.imageId = imageId;
        this.owner = owner;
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

    public Integer getImageId() {
        return imageId;
    }

    public boolean getActive() {
        return active;
    }

    public User getOwner() {
        return owner;
    }

    public Set<Product> getProducts() {
        return products;
    }

    @Override
    public boolean equals(Object o) {
        return (this == o) || (o instanceof Company c && id == c.id);
    }

    public double getAverageRating() {
        return averageRating;
    }
}