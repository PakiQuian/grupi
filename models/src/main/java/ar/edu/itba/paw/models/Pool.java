package ar.edu.itba.paw.models;

public class Pool {

    private final long id, minQuantity, productId;

    public Pool(final long id, final long minQuantity, final long productId) {
        this.id = id;
        this.minQuantity = minQuantity;
        this.productId = productId;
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
}
