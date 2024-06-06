package ar.edu.itba.paw.models.db;

import javax.persistence.*;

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

    /* default */
    protected Review() {
    }

    public Review(
            final User reviewer,
            final Product product,
            final String description,
            final double rating
    ) {
        this.reviewer = reviewer;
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

}
