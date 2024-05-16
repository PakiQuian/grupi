package ar.edu.itba.paw.models;

public class Pool {

    private final int id, minQuantity, productId, locationId;
    private final boolean finished, canceled;

    private Product product;
    private Location location;
    private int productsRequestedCount;

    public Pool(final int id, final int minQuantity, final int productId, final int locationId, final boolean finished, final boolean canceled) {
        this.id = id;
        this.minQuantity = minQuantity;
        this.productId = productId;
        this.locationId = locationId;
        this.finished = finished;
        this.canceled = canceled;
    }

    public Pool(final int id, final int minQuantity, final Product product, final Location location, final boolean finished, final int productsRequestedCount, final boolean canceled) {
        this(id, minQuantity, product.getId(), location.getId(), finished, canceled);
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

    public boolean isFinished() {
        return finished;
    }

    public int getProductsRequestedCount() {
        return productsRequestedCount;
    }

    public boolean isCanceled() {
        return canceled;
    }

}