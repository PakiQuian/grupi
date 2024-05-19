package ar.edu.itba.paw.models.db;

import org.hibernate.annotations.Formula;

import javax.persistence.*;

@Entity
@Table(name = "pools")
public class Pool {

    public enum Status {WAITING, DELIVERING, PAUSED, CANCELLED, FINISHED}

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "pools_id_seq")
    @SequenceGenerator(name = "pools_id_seq", sequenceName = "pools_id_seq", allocationSize = 1)
    private int id;

    @Column(nullable = false)
    private int minQuantity;

    @Enumerated(EnumType.ORDINAL)
    private Status status;

    @ManyToOne(fetch = FetchType.LAZY)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    private Location location;

    @Formula("(SELECT COUNT(*) FROM requests WHERE requests.pool_id = id)")
    private int productsRequestedCount;

    /* default */ protected Pool() {
    }

    public Pool(final int minQuantity, final Status status, final Product product, final Location location) {
        this.minQuantity = minQuantity;
        this.status = status;
        this.product = product;
        this.location = location;
    }

    public int getId() {
        return id;
    }

    public int getMinQuantity() {
        return minQuantity;
    }

    public Status getStatus() {
        return status;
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

}