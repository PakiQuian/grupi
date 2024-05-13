package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.Paginator;
import ar.edu.itba.paw.models.Pool;

import java.util.HashMap;
import java.util.Optional;

public interface PoolService {

    Pool create(final int minQuantity, final int productId, final int locationId);

    void edit(final int id, final int minQuantity);

    void updateFinished(final int id, final boolean finished);

    void updateCanceled(int id);

    Optional<Pool> findById(final int id);

    Paginator<Pool> getAll(final int page);

    Paginator<Pool> filter(final HashMap<String, Object> conditions, final int page);

}