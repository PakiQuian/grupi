package ar.edu.itba.paw.models;

public class Request {

    private final int id, quantity, userId, poolId;

    public Request(final int id, final int quantity, final int userId, final int poolId) {
        this.id = id;
        this.quantity = quantity;
        this.userId = userId;
        this.poolId = poolId;
    }

    public int getId() {
        return id;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getUserId() {
        return userId;
    }

    public int getPoolId() {
        return poolId;
    }

}

