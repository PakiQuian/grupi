package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.utils.Paginator;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.utils.QueryArguments;

import java.util.HashMap;
import java.util.Optional;

public interface PoolService {

    Pool create(final int minQuantity, final Product product, final Location location);

    void edit(final int id, final int minQuantity);

    void setStatus(final int id, final Pool.Status status);

    Optional<Pool> findById(final int id);

    Paginator<Pool> getAll(final int page);

    Paginator<Pool> filter(final QueryArguments conditions, final int page);

}