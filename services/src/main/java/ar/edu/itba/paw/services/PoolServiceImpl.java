package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.PoolDao;
import ar.edu.itba.paw.interfaces.service.LocationService;
import ar.edu.itba.paw.interfaces.service.PoolService;
import ar.edu.itba.paw.interfaces.service.ProductService;
import ar.edu.itba.paw.interfaces.service.RequestService;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class PoolServiceImpl implements PoolService {

    private final PoolDao poolDao;

    private final ProductService productService;
    private final LocationService locationService;
    private final RequestService requestService;

    @Autowired
    public PoolServiceImpl(final PoolDao poolDao, final ProductService productService, final LocationService locationService, final RequestService requestService) {
        this.poolDao = poolDao;
        this.productService = productService;
        this.locationService = locationService;
        this.requestService = requestService;
    }

    @Transactional
    @Override
    public Pool create(final int minQuantity, final int downPayment, final int productId, final int locationId) {
        final Product product = productService.findById(productId).orElseThrow();
        final Location location = locationService.findById(locationId).orElseThrow();
        return poolDao.create(minQuantity, downPayment, product, location);
    }

    @Transactional
    @Override
    public Pool copy(final int id) {
        final Pool pool = poolDao.findById(id).orElseThrow();
        return poolDao.create(pool.getMinQuantity(), pool.getDownPayment(), pool.getProduct(), pool.getLocation());
    }

    @Transactional
    @Override
    public void edit(final int id, final int minQuantity) {
        poolDao.edit(id, minQuantity);
    }

    @Transactional
    @Override
    public void delete(final int id) {
        final Pool pool = poolDao.findById(id).orElseThrow();
        pool.getRequests().forEach(request -> requestService.setStatus(request.getId(), Request.Status.REJECTED));
        poolDao.setStatus(id, Pool.Status.CANCELLED);
    }

    @Transactional
    @Override
    public void setStatus(final int id, final Pool.Status status) {
        poolDao.setStatus(id, status);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Pool> findById(final int id) {
        return poolDao.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Paginator<Pool> getAll(final int page) {
        return poolDao.getAll(page);
    }

    @Transactional(readOnly = true)
    @Override
    public Paginator<Pool> filter(final QueryArguments conditions, final int page, final String orderBy, final Boolean desc) {
        return poolDao.filter(conditions, Math.max(page, 0), orderBy, desc);
    }

    @Transactional(readOnly = true)
    @Override
    public Paginator<Pool> filter(final QueryArguments conditions, final int page, final int pageSize, final String orderBy, final Boolean desc) {
        return poolDao.filter(conditions, Math.max(page, 0), pageSize, orderBy, desc);
    }

}
