package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.PoolDao;
import ar.edu.itba.paw.interfaces.PoolService;
import ar.edu.itba.paw.models.Pool;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PoolServiceImpl implements PoolService {

    @Autowired
    private PoolDao poolDao;

    @Override
    public Pool create(final int minQuantity, final int productId) {
        return poolDao.create(minQuantity, productId);
    }

    @Override
    public Pool edit(final HashMap<String, Object> arguments, final int id) {
        return poolDao.edit(arguments, id);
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

}
