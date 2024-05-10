package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.Pool;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public interface PoolService {

    Pool create(final int minQuantity, final int productId, final int locationId);

    void edit(final int id, final int minQuantity);

    Optional<Pool> findById(final int id);

    List<Pool> getAll();

    List<Pool> filter(final HashMap<String, Object> conditions);

    void setActive(final int id, final boolean active);

}