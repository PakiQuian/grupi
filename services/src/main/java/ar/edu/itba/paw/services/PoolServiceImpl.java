package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.PoolDao;
import ar.edu.itba.paw.interfaces.exception.InvalidPoolStatusException;
import ar.edu.itba.paw.interfaces.exception.InvalidUriException;
import ar.edu.itba.paw.interfaces.exception.LocationNotFoundException;
import ar.edu.itba.paw.interfaces.exception.PoolNotFoundException;
import ar.edu.itba.paw.interfaces.exception.ProductNotFoundException;
import ar.edu.itba.paw.interfaces.service.*;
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
    public void edit(final int id, final Integer minQuantity, final String statusStr) {
        if (minQuantity != null) {
            poolDao.edit(id, minQuantity);
        }

        if (statusStr != null) {
            try {
                final Pool.Status status = Pool.Status.valueOf(statusStr);
                setStatus(id, status);
            } catch (Exception e) {
                throw new InvalidPoolStatusException();
            }
        }
    }

    @Transactional
    @Override
    public void delete(final int id) {
        final Pool pool = poolDao.findById(id).orElseThrow(PoolNotFoundException::new);
        if (pool.getStatus() != Pool.Status.AVAILABLE)
            return;
        pool.getRequests().forEach(request -> requestService.setStatus(request.getId(), Request.Status.REJECTED));
        poolDao.setStatus(id, Pool.Status.CANCELLED);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Pool> findById(final int id) {
        return poolDao.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Paginator<Pool> filter(final Integer productId, final String search, final String statusStr, final Integer companyId, final Double priceMin, final Double priceMax, final Integer locationId, final Integer categoryId, final int page, final String orderBy, final boolean desc) {
        return poolDao.filter(productId, search, statusStr, companyId, priceMin, priceMax, locationId, categoryId, Math.max(page, 0), orderBy, desc);
    }

    private void setStatus(final int id, final Pool.Status status) {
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
            throw new InvalidUriException();
        }
        String[] parts = uri.split("/");
        String lastPart = parts[parts.length - 1];
        try {
            return Integer.parseInt(lastPart);
        } catch (NumberFormatException e) {
            throw new InvalidUriException();
        }
    }

}
