package ar.edu.itba.paw.interfaces.dao;

import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;

import java.util.Optional;

public interface PoolDao {

    Pool create(final int minQuantity, final int downPayment, final double price, final Product product, final Location location);

    void edit(final int id, final int minQuantity);

    void setStatus(int id, Pool.Status status);

    Optional<Pool> findById(final int id);

    Paginator<Pool> getAll(final int page);

    Paginator<Pool> filter(final QueryArguments conditions, final int page, final String orderBy, final boolean desc);

    Paginator<Pool> filter(final QueryArguments conditions, final int page, final int pageSize, final String orderBy, final boolean desc);

}
