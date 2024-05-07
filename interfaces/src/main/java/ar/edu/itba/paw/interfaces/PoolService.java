package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Pool;
import ar.edu.itba.paw.models.Product;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public interface PoolService {

    Pool create(final int minQuantity, final int productId, final int locationId);

    void edit(final int id, final int minQuantity);

    Optional<Pool> findById(final int id);

    List<Pool> getPools();

    List<Pool> getPools(final int productId);

    List<Pool> getPools(final HashMap<String, Object> conditions);

    List<Pool> getPoolsFromCompany(final int companyId);

}