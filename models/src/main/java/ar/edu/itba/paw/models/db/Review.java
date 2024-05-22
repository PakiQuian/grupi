package ar.edu.itba.paw.models.db;

import javax.persistence.*;
import java.util.Set;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "review_id_seq")
    @SequenceGenerator(name = "review_id_seq", sequenceName = "review_id_seq", allocationSize = 1)
    private int id;

    @ManyToOne(optional = false)
    private User reviewer;

    @Column(nullable = false, length = 256)
    private String description;

    @Column(nullable = false, precision = 2)
    private double rating;

    @ManyToOne(optional = false)
    private Product product;

    @ManyToOne(optional = false)
    private Company company;

    /* default */ protected Review() {
    }

    public Review(
            final User reviewer, Company company , Product product, String description, double rating
    ) {
        this.reviewer=reviewer;
        this.company = company;
        this.product = product;
        this.description = description;
        this.rating = rating;
    }

    public int getId() {
        return id;
    }
    public User getReviewer() {
        return reviewer;
    }
    public Company getCompany() {
        return company;
    }
    public Product getProduct() {
        return product;
    }
    public String getDescription() {
        return description;
    }
    public double getRating() {
        return rating;
    }

    public void setUser(User user) {
        this.reviewer = user;
    }
    public void setCompany(Company company) {
        this.company = company;
    }
    public void setProduct(Product product) {
        this.product = product;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public void setRating(double rating) {
        this.rating = rating;
    }
}
