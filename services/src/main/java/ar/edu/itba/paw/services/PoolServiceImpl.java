package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.PoolDao;
import ar.edu.itba.paw.interfaces.service.PoolService;
import ar.edu.itba.paw.models.Pool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

@Service
public class PoolServiceImpl implements PoolService {

    private final PoolDao poolDao;

    @Autowired
    public PoolServiceImpl(final PoolDao poolDao) {
        this.poolDao = poolDao;
    }

    @Override
    public Pool create(final int minQuantity, final int productId, final int locationId) {
        return poolDao.create(minQuantity, productId, locationId);
    }

    @Override
    public void edit(final int id, final int minQuantity) {
        poolDao.edit(id, minQuantity);
    }

    @Override
    public Optional<Pool> findById(final int id) {
        return poolDao.findById(id);
    }

    @Override
    public List<Pool> getPools() {
        return poolDao.getPools();
    }

    @Override
    public List<Pool> getPools(final int productId) {
        return poolDao.getPools(productId);
    }

    @Override
    public List<Pool> getPools(final HashMap<String, Object> conditions) {
        return poolDao.getPools(conditions);
    }

    @Override
    public List<Pool> getPoolsFromCompany(final int companyId) {
        return poolDao.getPoolsFromCompany(companyId);
    }

}
