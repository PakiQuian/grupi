package ar.edu.itba.paw.models;

public class Request {

    private final int id, userId, poolId;
    private int quantity;
    private boolean delivered, accepted, rejected;

    private User user;
    private Pool pool;

    public Request(final int id, final int quantity, final int userId, final int poolId, final boolean delivered, final boolean accepted, final boolean rejected) {
        this.id = id;
        this.quantity = quantity;
        this.userId = userId;
        this.poolId = poolId;
        this.delivered = delivered;
        this.accepted = accepted;
        this.rejected = rejected;
    }

    public Request(final int id, final int quantity, final User user, final Pool pool, final boolean delivered, final boolean accepted, final boolean rejected) {
        this(id, quantity, user.getId(), pool.getId(), delivered, accepted, rejected);
        this.user = user;
        this.pool = pool;
    }

    public Request(final int id, final int quantity, final int userId, final Pool pool, final boolean delivered, final boolean accepted, final boolean rejected) {
        this(id, quantity, userId, pool.getId(), delivered, accepted, rejected);
        this.pool = pool;
    }

    public Request(int id, int quantity, int userId, int poolId, User user, final boolean delivered, final boolean accepted, final boolean rejected) {
        this(id, quantity, userId, poolId, delivered, accepted, rejected);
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

    public boolean isDelivered() {
        return delivered;
    }

    public void setDelivered(boolean delivered) {
        this.delivered = delivered;
    }

    public boolean isAccepted() {
        return accepted;
    }

    public void setAccepted(boolean accepted) {
        this.accepted = accepted;
    }

    public boolean isRejected() {
        return rejected;
    }

    public void setRejected(boolean rejected) {
        this.rejected = rejected;
    }

}
