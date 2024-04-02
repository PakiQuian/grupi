package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Pool;
import java.util.Optional;

public interface PoolService {

    Pool create(final long minQuantity, final long productId);

    Optional<Pool> findById(final long id);
}