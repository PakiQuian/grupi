package ar.edu.itba.paw.models;

import java.util.List;

public class Pool {

    private final long id, minQuantity, productId, locationId;
    private final boolean active;

    private Product product;
    private List<Request> requests;

    public Pool(final long id, final long minQuantity, final long productId, final long locationId, final boolean active) {
        this.id = id;
        this.minQuantity = minQuantity;
        this.productId = productId;
        this.locationId = locationId;
        this.active = active;
    }

    public Pool(final long id, final long minQuantity, final Product product, final long locationId, final boolean active) {
        this(id, minQuantity, product.getId(), locationId, active);
        this.product = product;
    }

    public long getId() {
        return id;
    }

    public long getMinQuantity() {
        return minQuantity;
    }

    public long getProductId() {
        return productId;
    }

    public Product getProduct() {
        return product;
    }

    public long getLocationId() {
        return locationId;
    }

    public boolean isActive() {
        return active;
    }

    public List<Request> getRequests() {
        return requests;
    }

    public void setRequests(List<Request> requests) {
        this.requests = requests;
    }

}