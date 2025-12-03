package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.PoolDao;
import ar.edu.itba.paw.interfaces.exception.PoolNotFoundException;
import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.interfaces.service.PoolService;
import ar.edu.itba.paw.interfaces.service.RequestService;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;

@Service
public class PoolServiceImpl implements PoolService {

    private final PoolDao poolDao;

    private final RequestService requestService;
    private final EmailService emailService;

    @Autowired
    public PoolServiceImpl(final PoolDao poolDao, final RequestService requestService, final EmailService emailService) {
        this.poolDao = poolDao;
        this.requestService = requestService;
        this.emailService = emailService;
    }

    @Transactional
    @Override
    public Pool create(final int minQuantity, final int downPayment, final Product product, final Location location) {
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
            } break;

            case FINISHED: {
                preloadPoolRequests(pool);
                emailService.sendPoolFinishedEmail(pool, LocaleContextHolder.getLocale());
            } break;

            case CANCELLED: {
                preloadPoolRequests(pool);
                emailService.sendPoolCancelledEmail(pool, LocaleContextHolder.getLocale());
            } break;
        }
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

}
