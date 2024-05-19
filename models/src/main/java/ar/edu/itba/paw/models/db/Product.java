package ar.edu.itba.paw.models.db;

import javax.persistence.*;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "products_id_seq")
    @SequenceGenerator(name = "products_id_seq", sequenceName = "products_id_seq", allocationSize = 1)
    private int id;

    @Column(nullable = false, length = 30)
    private String name;

    @Column(nullable = false, length = 100)
    private String description;

    @Column(nullable = false, precision = 2)
    private double price;

    @Column(nullable = false)
    private int imageId;

    @ManyToOne(fetch = FetchType.LAZY)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    private Category category;

    /* default */ protected Product() {
    }

    public Product(
            final String name,
            final String description,
            final double price,
            final int imageId,
            final Company company,
            final Category category
    ) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.imageId = imageId;
        this.company = company;
        this.category = category;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public double getPrice() {
        return price;
    }

    public int getImageId() {
        return imageId;
    }

    public Company getCompany() {
        return company;
    }

    public Category getCategory() {
        return category;
    }

}
