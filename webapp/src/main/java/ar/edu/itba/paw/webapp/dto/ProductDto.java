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

    private URI self;
    private URI pools;
    private URI reviews;
    private URI image;
    private URI company;
    private URI category;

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

        // URIs
        dto.self = uriInfo.getBaseUriBuilder().path("api/products").path(String.valueOf(product.getId())).build();
        dto.pools = uriInfo.getBaseUriBuilder().path("api/pools").queryParam("product_id",  String.valueOf(product.getId())).build();
        dto.reviews = uriInfo.getBaseUriBuilder().path("api/products").path(String.valueOf(product.getId())).path("reviews").build();
        dto.image = uriInfo.getBaseUriBuilder().path("api/documents").path(String.valueOf(product.getDocumentId())).build();
        dto.company = uriInfo.getBaseUriBuilder().path("api/companies").path(String.valueOf(product.getCompany().getId())).build();
        dto.category = uriInfo.getBaseUriBuilder().path("api/categories").path(String.valueOf(product.getCategory().getId())).build();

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

    public URI getCompany() {
        return company;
    }

    public void setCompany(URI company) {
        this.company = company;
    }

    public URI getCategory() {
        return category;
    }

    public void setCategory(URI category) {
        this.category = category;
    }

    public URI getImage() {
        return image;
    }

    public void setImage(URI image) {
        this.image = image;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, description, price, rating, fiveStars, fourStars, threeStars, twoStars, oneStar, self, pools, reviews, image, company, category);
    }

}
