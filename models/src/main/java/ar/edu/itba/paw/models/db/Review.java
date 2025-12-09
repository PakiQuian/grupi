package ar.edu.itba.paw.models.db;

import javax.persistence.*;
import java.util.Date;
import java.util.Objects;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "reviews_id_seq")
    @SequenceGenerator(name = "reviews_id_seq", sequenceName = "reviews_id_seq", allocationSize = 1)
    private int id;

    @ManyToOne(optional = false)
    private User reviewer;

    @ManyToOne(optional = false)
    private Product product;

    @Column(nullable = false, precision = 2)
    private double rating;

    @Column(nullable = false, length = 1024)
    private String description;

    @Column(name = "created_at", nullable = false)
    private Date createdAt;

    /* default */
    protected Review() {
    }

    public Review(
            final User reviewer,
            final Product product,
            final String description,
            final double rating,
            final Date createdAt
    ) {
        this.reviewer = reviewer;
        this.product = product;
        this.description = description;
        this.rating = rating;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public User getReviewer() {
        return reviewer;
    }

    public Product getProduct() {
        return product;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, rating, description, createdAt);
    }

}
