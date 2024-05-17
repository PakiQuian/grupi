package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.PoolDao;
import ar.edu.itba.paw.interfaces.service.PoolService;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.utils.Paginator;
import ar.edu.itba.paw.models.utils.QueryArguments;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class PoolServiceImpl implements PoolService {

    private final PoolDao poolDao;

    @Autowired
    public PoolServiceImpl(final PoolDao poolDao) {
        this.poolDao = poolDao;
    }

    @Transactional
    @Override
    public Pool create(final int minQuantity, final int productId, final int locationId) {
        return poolDao.create(minQuantity, productId, locationId);
    }

    @Transactional
    @Override
    public void edit(final int id, final int minQuantity) {
        poolDao.edit(id, minQuantity);
    }

    @Transactional
    @Override
    public void setStatus(final int id, final int status) {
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
    public Paginator<Pool> filter(final QueryArguments conditions, final int page) {
        return poolDao.filter(conditions, page);
    }

}
