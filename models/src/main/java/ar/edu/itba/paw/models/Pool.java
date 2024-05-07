package ar.edu.itba.paw.models;

import java.util.List;

public class Pool {

    private final int id, minQuantity, productId, locationId;
    private final boolean active;

    private Product product;
    private List<Request> requests;

    public Pool(final int id, final int minQuantity, final int productId,final int locationId, final boolean active) {
        this.id = id;
        this.minQuantity = minQuantity;
        this.productId = productId;
        this.locationId = locationId;
        this.active = active;
    }

    public Pool(final int id, final int minQuantity, final Product product, final int locationId, final boolean active) {
        this(id, minQuantity, product.getId(), locationId, active);
        this.product = product;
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

    public List<Request> getRequests() {
        return requests;
    }

    public void setRequests(List<Request> requests) {
        this.requests = requests;
    }

}