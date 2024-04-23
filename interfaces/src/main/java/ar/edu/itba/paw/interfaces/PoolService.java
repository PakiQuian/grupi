package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Pool;
import ar.edu.itba.paw.models.Product;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public interface PoolService {

    Pool create(final int minQuantity, final int productId);

    Pool edit(final HashMap<String, Object> arguments, final int id);

    Optional<Pool> findById(final int id);

    List<Pool> getPools();

    List<Pool> getPools(final int productId);

}