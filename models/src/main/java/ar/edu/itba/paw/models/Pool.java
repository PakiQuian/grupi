package ar.edu.itba.paw.models;

public class Pool {

    private final int id, minQuantity, productId;
    private final boolean active;
    private final int requestsCount;

    private Product product;

    public Pool(final int id, final int minQuantity, final int productId, final boolean active, final int requestsCount) {
        this.id = id;
        this.minQuantity = minQuantity;
        this.productId = productId;
        this.active = active;
        this.requestsCount = requestsCount;
    }

    public Pool(final int id, final int minQuantity, final Product product, final boolean active, final int requestsCount) {
        this(id, minQuantity, product.getId(), active, requestsCount);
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