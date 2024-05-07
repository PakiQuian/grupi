package ar.edu.itba.paw.models;

public class Request {

    private final int id, userId, poolId;
    private int quantity;

    private Pool pool;

    private User user;

    public Request(final int id, final int quantity, final int userId, final int poolId) {
        this.id = id;
        this.quantity = quantity;
        this.userId = userId;
        this.poolId = poolId;
    }

    public Request(final int id, final int quantity, final int userId, final int poolId, final Pool pool) {
        this(id, quantity, userId, poolId);
        this.pool = pool;

    }


    public Request(int id, int quantity, int userId, int poolId, User user) {
        this(id, quantity, userId, poolId);
        this.user = user;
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

    public Pool getPool() {
        return pool;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public User getUser() {
        return user;
    }
}

