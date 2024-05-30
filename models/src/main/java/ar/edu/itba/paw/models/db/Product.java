package ar.edu.itba.paw.models.db;

import org.hibernate.annotations.Formula;

import javax.persistence.*;
import java.util.Set;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "product_id_seq")
    @SequenceGenerator(name = "product_id_seq", sequenceName = "product_id_seq", allocationSize = 1)
    private int id;

    @Column(nullable = false, length = 30)
    private String name;

    @Column(nullable = false, length = 100)
    private String description;

    @Column(nullable = false, precision = 2)
    private double price;

    @Column(nullable = false)
    private boolean active;

    @Column(nullable = false, name = "image_id")
    private int imageId;

    @ManyToOne(optional = false)
    private Company company;

    @ManyToOne(optional = false)
    private Category category;

    @OneToMany(mappedBy = "product", fetch = FetchType.EAGER)
    private Set<Pool> pools;

    @Formula("(SELECT COALESCE(AVG(re.rating),2.5) FROM reviews re WHERE re.product_id = id)")
    private double averageRating;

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
        this.active = true;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getImageId() {
        return imageId;
    }

    public void setImageId(int imageId) {
        this.imageId = imageId;
    }

    public Company getCompany() {
        return company;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public double getAverageRating() {
        return averageRating;
    }
    public Set<Pool> getPools() {
        return pools;
    }

    public void setPools(Set<Pool> pools) {
        this.pools = pools;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

}
