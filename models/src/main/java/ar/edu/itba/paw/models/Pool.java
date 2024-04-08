package ar.edu.itba.paw.models;

import java.util.List;

public class Pool {

    private final long id, minQuantity, productId;

    private Product product;
    private List<Request> requests;

    public Pool(final long id, final long minQuantity, final long productId) {
        this.id = id;
        this.minQuantity = minQuantity;
        this.productId = productId;
    }

    public Pool(final long id, final long minQuantity, final Product product) {
        this(id, minQuantity, product.getId());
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

    public List<Request> getRequests() {
        return requests;
    }

    public void setRequests(List<Request> requests) {
        this.requests = requests;
    }

}