package ar.edu.itba.paw.models.db;

import javax.persistence.*;

@Entity
@Table(name = "requests")
public class Request {

    public enum Status {PENDING, ACCEPTED, REJECTED, DELIVERED}

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "requests_id_seq")
    @SequenceGenerator(name = "requests_id_seq", sequenceName = "requests_id_seq", allocationSize = 1)
    private int id;

    @Enumerated(EnumType.ORDINAL)
    private Status status;

    @Column(nullable = false)
    private int quantity;

    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    private Pool pool;

    /* default */ protected Request() {
    }

    public Request(final int quantity, final Status status, final User user, final Pool pool) {
        this.quantity = quantity;
        this.status = status;
        this.user = user;
        this.pool = pool;
    }

    public int getId() {
        return id;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Status getStatus() {
        return status;
    }

    public Pool getPool() {
        return pool;
    }

    public User getUser() {
        return user;
    }

}
