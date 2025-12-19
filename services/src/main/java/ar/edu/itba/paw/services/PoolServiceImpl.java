package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.PoolDao;
import ar.edu.itba.paw.interfaces.exception.LocationNotFoundException;
import ar.edu.itba.paw.interfaces.exception.PoolNotFoundException;
import ar.edu.itba.paw.interfaces.exception.ProductNotFoundException;
import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.interfaces.service.LocationService;
import ar.edu.itba.paw.interfaces.service.PoolService;
import ar.edu.itba.paw.interfaces.service.ProductService;
import ar.edu.itba.paw.interfaces.service.RequestService;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.paginator.Paginator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;

@Service
public class PoolServiceImpl implements PoolService {

    private final PoolDao poolDao;
    private final ProductService productService;
    private final LocationService locationService;
    private final RequestService requestService;
    private final EmailService emailService;

    @Autowired
    public PoolServiceImpl(final PoolDao poolDao, final ProductService productService, final LocationService locationService, @Lazy final RequestService requestService, final EmailService emailService) {
        this.poolDao = poolDao;
        this.productService = productService;
        this.locationService = locationService;
        this.requestService = requestService;
        this.emailService = emailService;
    }

    @Transactional
    @Override
    public Pool create(final int minQuantity, final int downPayment, final String productUri, final String locationUri) {
        final int productId = extractIdFromUri(productUri);
        final Product product = productService.findById(productId).orElseThrow(ProductNotFoundException::new);
        final int locationId = extractIdFromUri(locationUri);
        final Location location = locationService.findById(locationId).orElseThrow(LocationNotFoundException::new);
        return poolDao.create(minQuantity, downPayment, product.getPrice(), product, location);
    }

    @Transactional
    @Override
    public Pool copy(final int id) {
        final Pool pool = poolDao.findById(id).orElseThrow(PoolNotFoundException::new);
        return poolDao.create(pool.getMinQuantity(), pool.getDownPayment(), pool.getPrice(), pool.getProduct(), pool.getLocation());
    }

    @Transactional
    @Override
    public void edit(final int id, final int minQuantity) {
        poolDao.edit(id, minQuantity);
    }

    @Transactional
    @Override
    public void patchPool(final int id, final Integer minQuantity, final Pool.Status status) {
        if (minQuantity != null) {
            poolDao.edit(id, minQuantity);
        }

        if (status != null) {
            setStatus(id, status);
        }
    }

    @Transactional
    @Override
    public void delete(final int id) {
        final Pool pool = poolDao.findById(id).orElseThrow(PoolNotFoundException::new);
        pool.getRequests().forEach(request -> requestService.setStatus(request.getId(), Request.Status.REJECTED));
        poolDao.setStatus(id, Pool.Status.CANCELLED);
    }

    @Transactional
    @Override
    public void setStatus(final int id, final Pool.Status status) {
        final Pool pool = poolDao.findById(id).orElseThrow(PoolNotFoundException::new);
        poolDao.setStatus(id, status);

        switch (status) {
            case DELIVERING: {
                preloadPoolRequests(pool);
                emailService.sendPoolStartsDeliveringEmail(pool, LocaleContextHolder.getLocale());
            }
            break;

            case FINISHED: {
                preloadPoolRequests(pool);
                emailService.sendPoolFinishedEmail(pool, LocaleContextHolder.getLocale());
            }
            break;

            case CANCELLED: {
                preloadPoolRequests(pool);
                emailService.sendPoolCancelledEmail(pool, LocaleContextHolder.getLocale());
            }
            break;
        }
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Pool> findById(final int id) {
        return poolDao.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Paginator<Pool> filter(final Integer productId, final String search, final String statusStr, final Integer companyId, final Double priceMin, final Double priceMax, final Integer locationId, final Integer categoryId, final int page, final String orderBy, final Boolean desc) {
        return poolDao.filter(productId, search, statusStr, companyId, priceMin, priceMax, locationId, categoryId, Math.max(page, 0), orderBy, desc);
    }

    private void preloadPoolRequests(final Pool pool) {
        if (pool == null)
            return;
        final Set<Request> requests = pool.getRequests();
        if (requests == null)
            return;
        requests.forEach(r -> {
            r.getId();
            if (r.getUser() != null) {
                r.getUser().getEmail();
            }
        });
    }

    private int extractIdFromUri(final String uri) {
        if (uri == null || uri.isEmpty()) {
            throw new IllegalArgumentException("URI cannot be null or empty");
        }
        String[] parts = uri.split("/");
        String lastPart = parts[parts.length - 1];
        try {
            return Integer.parseInt(lastPart);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid URI format: last segment must be a number");
        }
    }

}
