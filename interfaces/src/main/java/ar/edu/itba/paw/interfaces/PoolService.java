package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Pool;

import java.util.List;
import java.util.Optional;

public interface PoolService {

    Pool create(final long minQuantity, final long productId, final long locationId);

    Optional<Pool> findById(final long id);

    List<Pool> getPools();

    List<Pool> getPools(final long productId);

}