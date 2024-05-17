package ar.edu.itba.paw.models.db;

public class Request {
    public enum Status {PENDING, ACCEPTED, REJECTED, DELIVERED}
    private final int id, userId, poolId;
    private final Status status;
    private int quantity;
    private User user;
    private Pool pool;

    public Request(final int id, final int quantity, final int userId, final int poolId, final int status) {
        this.id = id;
        this.quantity = quantity;
        this.userId = userId;
        this.poolId = poolId;
        this.status = Status.values()[status];
    }

    public Request(final int id, final int quantity, final User user, final Pool pool, final int status) {
        this(id, quantity, user.getId(), pool.getId(), status);
        this.user = user;
        this.pool = pool;
    }

    public Request(final int id, final int quantity, final int userId, final Pool pool, final int status) {
        this(id, quantity, userId, pool.getId(), status);
        this.pool = pool;
    }

    public Request(int id, int quantity, int userId, int poolId, User user, final int status) {
        this(id, quantity, userId, poolId, status);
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

    public Status getStatus() {
        return status;
    }

}
