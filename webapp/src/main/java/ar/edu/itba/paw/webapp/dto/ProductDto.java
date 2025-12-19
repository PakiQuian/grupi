package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.db.Product;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.Objects;
import java.util.function.Function;

public class ProductDto {

    private int id;
    private String name;
    private String description;
    private double price;
    private double rating;
    private int fiveStars;
    private int fourStars;
    private int threeStars;
    private int twoStars;
    private int oneStar;

    private URI selfUri;
    private URI imageUri;
    private URI companyUri;
    private URI categoryUri;
    private URI poolsUri;
    private URI reviewsUri;

    public static Function<Product, ProductDto> mapper(UriInfo uriInfo) {
        return p -> fromProduct(uriInfo, p);
    }

    public static ProductDto fromProduct(UriInfo uriInfo, Product product) {
        final ProductDto dto = new ProductDto();

        dto.id = product.getId();
        dto.name = product.getName();
        dto.description = product.getDescription();
        dto.price = product.getPrice();
        dto.rating = product.getRating();
        dto.fiveStars = product.getFiveStars();
        dto.fourStars = product.getFourStars();
        dto.threeStars = product.getThreeStars();
        dto.twoStars = product.getTwoStars();
        dto.oneStar = product.getOneStar();

        dto.selfUri = uriInfo.getBaseUriBuilder().path("api/products").path(String.valueOf(product.getId())).build();
        dto.imageUri = uriInfo.getBaseUriBuilder().path("api/documents").path(String.valueOf(product.getImage().getId())).build();
        dto.companyUri = uriInfo.getBaseUriBuilder().path("api/companies").path(String.valueOf(product.getCompany().getId())).build();
        dto.categoryUri = uriInfo.getBaseUriBuilder().path("api/categories").path(String.valueOf(product.getCategory().getId())).build();
        dto.poolsUri = uriInfo.getBaseUriBuilder().path("api/pools").queryParam("product_id", String.valueOf(product.getId())).build();
        dto.reviewsUri = uriInfo.getBaseUriBuilder().path("api/products").path(String.valueOf(product.getId())).path("reviews").build();

        return dto;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public URI getSelfUri() {
        return selfUri;
    }

    public void setSelfUri(URI selfUri) {
        this.selfUri = selfUri;
    }

    public URI getImageUri() {
        return imageUri;
    }

    public void setImageUri(URI imageUri) {
        this.imageUri = imageUri;
    }

    public URI getCompanyUri() {
        return companyUri;
    }

    public void setCompanyUri(URI companyUri) {
        this.companyUri = companyUri;
    }

    public URI getCategoryUri() {
        return categoryUri;
    }

    public void setCategoryUri(URI categoryUri) {
        this.categoryUri = categoryUri;
    }

    public URI getPoolsUri() {
        return poolsUri;
    }

    public void setPoolsUri(URI poolsUri) {
        this.poolsUri = poolsUri;
    }

    public URI getReviewsUri() {
        return reviewsUri;
    }

    public void setReviewsUri(URI reviewsUri) {
        this.reviewsUri = reviewsUri;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, description, price, rating, fiveStars, fourStars, threeStars, twoStars, oneStar, selfUri, imageUri, companyUri, categoryUri, poolsUri, reviewsUri);
    }

}
