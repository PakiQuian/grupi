package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.db.Review;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.Date;
import java.util.function.Function;

public class ReviewDto {

    private int id;
    private double rating;
    private String description;
    private Date createdAt;
    private int reviewerId;
    private int productId;

    private URI self;
    private URI reviewer;
    private URI product;

    public static Function<Review, ReviewDto> mapper(UriInfo uriInfo, int productId) {
        return r -> fromReview(uriInfo, productId, r);
    }

    public static ReviewDto fromReview(UriInfo uriInfo, int productId, Review review) {
        final ReviewDto dto = new ReviewDto();

        dto.id = review.getId();
        dto.rating = review.getRating();
        dto.description = review.getDescription();
        dto.createdAt = review.getCreatedAt();
        dto.reviewerId = review.getReviewer().getId();
        dto.productId = review.getProduct().getId();

        // URIs
        dto.self = uriInfo.getBaseUriBuilder()
                .path("api/products")
                .path(String.valueOf(productId))
                .path("reviews")
                .path(String.valueOf(review.getId()))
                .build();
        dto.reviewer = uriInfo.getBaseUriBuilder().path("api/users").path(String.valueOf(review.getReviewer().getId())).build();
        dto.product = uriInfo.getBaseUriBuilder().path("api/products").path(String.valueOf(review.getProduct().getId())).build();

        return dto;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public int getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(int reviewerId) {
        this.reviewerId = reviewerId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public URI getSelf() {
        return self;
    }

    public void setSelf(URI self) {
        this.self = self;
    }

    public URI getReviewer() {
        return reviewer;
    }

    public void setReviewer(URI reviewer) {
        this.reviewer = reviewer;
    }

    public URI getProduct() {
        return product;
    }

    public void setProduct(URI product) {
        this.product = product;
    }

}

