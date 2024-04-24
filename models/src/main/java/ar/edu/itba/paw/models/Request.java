package ar.edu.itba.paw.models;

public class Request {

    private final long id, quantity, userId, poolId;

    public Request(final long id, final long quantity, final long userId, final long poolId) {
        this.id = id;
        this.quantity = quantity;
        this.userId = userId;
        this.poolId = poolId;
    }

    public long getId() {
        return id;
    }

    public long getQuantity() {
        return quantity;
    }

    public long getUserId() {
        return userId;
    }

    public long getPoolId() {
        return poolId;
    }

}

