package ar.edu.itba.paw.models;

public class Pool {

    private final int id, minQuantity, productId, locationId;
    private final boolean active;

    private int requestsCount;
    private Product product;

    public Pool(final int id, final int minQuantity, final int productId, final int locationId, final boolean active) {
        this.id = id;
        this.minQuantity = minQuantity;
        this.productId = productId;
        this.locationId = locationId;
        this.active = active;
    }

    public Pool(final int id, final int minQuantity, final Product product, final int locationId, final boolean active, final int requestsCount) {
        this(id, minQuantity, product.getId(), locationId, active);
        this.product = product;
        this.requestsCount = requestsCount;
    }

    public int getId() {
        return id;
    }

    public int getMinQuantity() {
        return minQuantity;
    }

    public int getProductId() {
        return productId;
    }

    public int getLocationId() {
        return locationId;
    }

    public Product getProduct() {
        return product;
    }

    public boolean isActive() {
        return active;
    }

    public int getRequestsCount() {
        return requestsCount;
    }

}