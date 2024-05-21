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

    @ManyToOne(optional = true)
    private Product reviewedProduct;

    @ManyToOne(optional = true)
    private Company reviewedCompany;

    /* default */ protected Review() {
    }

    public Review(
            final User reviewer, Company reviewedCompany , Product reviewedProduct, String description, double rating
    ) {
        this.reviewer=reviewer;
        this.reviewedCompany = reviewedCompany;
        this.reviewedProduct = reviewedProduct;
        this.description = description;
        this.rating = rating;
    }

    public int getId() {
        return id;
    }
    public User getReviewer() {
        return reviewer;
    }
    public Company getReviewedCompany() {
        return reviewedCompany;
    }
    public Product getReviewedProduct() {
        return reviewedProduct;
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
        this.reviewedCompany = company;
    }
    public void setProduct(Product product) {
        this.reviewedProduct = product;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public void setRating(double rating) {
        this.rating = rating;
    }
}
