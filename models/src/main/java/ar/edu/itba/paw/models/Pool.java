package ar.edu.itba.paw.models;

import java.util.List;

public class Pool {

    private final long id, minQuantity, productId;
    private boolean active;

    private Product product;
    private List<Request> requests;

    public Pool(final long id, final long minQuantity, final long productId, final boolean active) {
        this.id = id;
        this.minQuantity = minQuantity;
        this.productId = productId;
        this.active = active;
    }

    public Pool(final long id, final long minQuantity, final Product product, final boolean active) {
        this(id, minQuantity, product.getId(), active);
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

    public boolean isActive() {
        return active;
    }

    public Product getProduct() {
        return product;
    }

    public List<Request> getRequests() {
        return requests;
    }

    public void setRequests(List<Request> requests) {
        this.requests = requests;
    }

}