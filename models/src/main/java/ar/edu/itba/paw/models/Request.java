package ar.edu.itba.paw.models;

public class Request {

    private final long id, customerId, poolId;
    private long quantity;

    public Request(final long id, final long quantity, final long customerId, final long poolId) {
        this.id = id;
        this.quantity = quantity;
        this.customerId = customerId;
        this.poolId = poolId;
    }

    public long getId() {
        return id;
    }

    public long getQuantity() {
        return quantity;
    }

    public long getCustomerId() {
        return customerId;
    }

    public long getPoolId() {
        return poolId;
    }

    public void setQuantity(long quantity) {
        this.quantity = quantity;
    }
}

