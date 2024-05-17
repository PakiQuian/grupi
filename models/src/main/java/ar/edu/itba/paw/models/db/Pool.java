package ar.edu.itba.paw.models.db;

public class Pool {
    public enum Status {WAITING, DELIVERING, PAUSED, CANCELLED, FINISHED}
    private final int id, minQuantity, productId, locationId;
    private final Status status;
    private Product product;
    private Location location;
    private int productsRequestedCount;

    public Pool(final int id, final int minQuantity, final int productId, final int locationId, final int status) {
        this.id = id;
        this.minQuantity = minQuantity;
        this.productId = productId;
        this.locationId = locationId;
        this.status = Status.values()[status];
    }

    public Pool(final int id, final int minQuantity, final Product product, final Location location, final int productsRequestedCount, final int status) {
        this(id, minQuantity, product.getId(), location.getId(), status);
        this.product = product;
        this.location = location;
        this.productsRequestedCount = productsRequestedCount;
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

    public Location getLocation() {
        return location;
    }

    public int getProductsRequestedCount() {
        return productsRequestedCount;
    }

    public Status getStatus() {
        return status;
    }

}