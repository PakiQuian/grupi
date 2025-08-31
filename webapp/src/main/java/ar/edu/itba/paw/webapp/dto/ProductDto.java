package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.db.Product;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.function.Function;

public class ProductDto {

    private String name;
    private String description;
    private double price;
    private double rating;
    private int fiveStars;
    private int fourStars;
    private int threeStars;
    private int twoStars;
    private int oneStar;

    private URI self;
    private URI pools;
    private URI reviews;

    public static Function<Product, ProductDto> mapper(UriInfo uriInfo) {
        return p -> fromProduct(uriInfo, p);
    }

    public static ProductDto fromProduct(UriInfo uriInfo, Product product) {
        final ProductDto dto = new ProductDto();

        dto.name = product.getName();
        dto.description = product.getDescription();
        dto.price = product.getPrice();
        dto.rating = product.getRating();
        dto.fiveStars = product.getFiveStars();
        dto.fourStars = product.getFourStars();
        dto.threeStars = product.getThreeStars();
        dto.twoStars = product.getTwoStars();
        dto.oneStar = product.getOneStar();

        // URIs
        dto.self = uriInfo.getBaseUriBuilder().path("api/products").path(String.valueOf(product.getId())).build();
        dto.pools = uriInfo.getBaseUriBuilder().path("api/pools").queryParam("product_id",  String.valueOf(product.getId())).build();
        dto.reviews = uriInfo.getBaseUriBuilder().path("api/products").path(String.valueOf(product.getId())).path("reviews").build();

        return dto;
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

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public int getFiveStars() {
        return fiveStars;
    }

    public void setFiveStars(int fiveStars) {
        this.fiveStars = fiveStars;
    }

    public int getFourStars() {
        return fourStars;
    }

    public void setFourStars(int fourStars) {
        this.fourStars = fourStars;
    }

    public int getThreeStars() {
        return threeStars;
    }

    public void setThreeStars(int threeStars) {
        this.threeStars = threeStars;
    }

    public int getTwoStars() {
        return twoStars;
    }

    public void setTwoStars(int twoStars) {
        this.twoStars = twoStars;
    }

    public int getOneStar() {
        return oneStar;
    }

    public void setOneStar(int oneStar) {
        this.oneStar = oneStar;
    }

    public URI getSelf() {
        return self;
    }

    public void setSelf(URI self) {
        this.self = self;
    }

    public URI getPools() {
        return pools;
    }

    public void setPools(URI pools) {
        this.pools = pools;
    }

    public URI getReviews() {
        return reviews;
    }

    public void setReviews(URI reviews) {
        this.reviews = reviews;
    }

}
