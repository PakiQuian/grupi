package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.paginator.Paginator;

import java.util.Optional;

public interface PoolService {

    Pool create(final int minQuantity, final int downPayment, final String productUri, final String locationUri);

    Pool copy(final int id);

    void edit(final int id, final int minQuantity);

    void patchPool(final int id, final Integer minQuantity, final Pool.Status status);

    void delete(int id);

    void setStatus(final int id, final Pool.Status status);

    Optional<Pool> findById(final int id);

    Paginator<Pool> filter(final Integer productId, final String search, final String statusStr, final Integer companyId, final Double priceMin, final Double priceMax, final Integer locationId, final Integer categoryId, final int page, final String orderBy, final Boolean desc);

}