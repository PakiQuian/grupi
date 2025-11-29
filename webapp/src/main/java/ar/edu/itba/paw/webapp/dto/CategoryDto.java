package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.db.Category;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.Objects;
import java.util.function.Function;

public class CategoryDto {

    private int id;
    private String name;
    private String iconName;
    private int productsCount;
    private int poolsCount;

    private URI self;
    private URI products;

    public static Function<Category, CategoryDto> mapper(UriInfo uriInfo) {
        return c -> fromCategory(uriInfo, c);
    }

    public static CategoryDto fromCategory(UriInfo uriInfo, Category category) {
        final CategoryDto dto = new CategoryDto();

        dto.id = category.getId();
        dto.name = category.getName();
        dto.iconName = category.getIconName();
        dto.productsCount = category.getProductsCount();
        dto.poolsCount = category.getPoolsCount();

        // URIs
        dto.self = uriInfo.getBaseUriBuilder().path("api/categories").path(String.valueOf(category.getId())).build();
        dto.products = uriInfo.getBaseUriBuilder().path("api/products").queryParam("category_id", String.valueOf(category.getId())).build();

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

    public String getIconName() {
        return iconName;
    }

    public void setIconName(String iconName) {
        this.iconName = iconName;
    }

    public int getProductsCount() {
        return productsCount;
    }

    public void setProductsCount(int productsCount) {
        this.productsCount = productsCount;
    }

    public int getPoolsCount() {
        return poolsCount;
    }

    public void setPoolsCount(int poolsCount) {
        this.poolsCount = poolsCount;
    }

    public URI getSelf() {
        return self;
    }

    public void setSelf(URI self) {
        this.self = self;
    }

    public URI getProducts() {
        return products;
    }

    public void setProducts(URI products) {
        this.products = products;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, iconName, productsCount, poolsCount, self, products);
    }

}
