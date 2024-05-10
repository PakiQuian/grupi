package ar.edu.itba.paw.models;

public class Request {

    private final int id, userId, poolId;
    private int quantity;
    private boolean active;

    private User user;
    private Pool pool;

    public Request(final int id, final int quantity, final int userId, final int poolId, final boolean active) {
        this.id = id;
        this.quantity = quantity;
        this.userId = userId;
        this.poolId = poolId;
        this.active = active;
    }

    public Request(final int id, final int quantity, final User user, final Pool pool, final boolean active) {
        this(id, quantity, user.getId(), pool.getId(), active);
        this.user = user;
        this.pool = pool;
    }

    public Request(final int id, final int quantity, final int userId, final Pool pool, final boolean active) {
        this(id, quantity, userId, pool.getId(), active);
        this.pool = pool;
    }

    public Request(int id, int quantity, int userId, int poolId, User user, final boolean active) {
        this(id, quantity, userId, poolId, active);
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

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

}
