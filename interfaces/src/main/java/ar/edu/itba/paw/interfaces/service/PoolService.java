package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;

import java.util.Optional;

public interface PoolService {

    Pool create(final int minQuantity, final int downPayment, final Product product, final Location location);

    Pool copy(final int id);

    void edit(final int id, final int minQuantity);

    void delete(int id);

    void setStatus(final int id, final Pool.Status status);

    Optional<Pool> findById(final int id);

    Paginator<Pool> getAll(final int page);

    Paginator<Pool> filter(final QueryArguments conditions, final int page, final String orderBy, final Boolean desc);

    Paginator<Pool> filter(final QueryArguments conditions, final int page, final int pageSize, final String orderBy, final Boolean desc);

}