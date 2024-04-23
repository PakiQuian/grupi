package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Pool;
import ar.edu.itba.paw.models.Product;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public interface PoolService {

    Pool create(final long minQuantity, final long productId);
    Pool edit(final HashMap<String, Object> arguments, final long id);
    Optional<Pool> findById(final long id);

    List<Pool> getPools();

    List<Pool> getPools(final long productId);

}