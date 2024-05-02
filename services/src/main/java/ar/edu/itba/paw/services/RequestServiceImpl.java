package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.PoolService;
import ar.edu.itba.paw.interfaces.RequestDao;
import ar.edu.itba.paw.interfaces.RequestService;
import ar.edu.itba.paw.models.Pool;
import ar.edu.itba.paw.models.Request;

import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import utils.Pair;

@Service
public class RequestServiceImpl implements RequestService {

    @Autowired
    private RequestDao requestDao;

    @Autowired
    private PoolService PoolService;

    @Override
    public Request create(final int quantity, final int customerId, final int poolId) {
        return requestDao.create(quantity, customerId, poolId);
    }

    @Override
    public Optional<Request> findById(final int id) {
        return requestDao.findById(id);
    }

    @Override
    public List<Request> getRequests(final int poolId){
        return requestDao.getRequests(poolId);
    }

    @Override
    public void delete(final int id){
        requestDao.delete(id);
    }

    @Override
    public void edit(final int id, final long quantity){
        requestDao.edit(id, quantity);
    }

    @Override
    public List<Request> getRequestsByUser(final int userId){
        return requestDao.getRequestsByUser(userId);
    }

    @Override
    public Request getRequestsByUserFromProduct(final int userId, final int productId){
        return requestDao.getRequestsByUserFromProduct(userId, productId);
    }

    @Override
    public List<Pair<Request, Pool>> getRequestsByUserWithPool(final int userId) {
        List<Pair<Request, Pool>> list = new ArrayList<>();
        List<Request> requests = getRequestsByUser(userId);
        requests.forEach(request -> {
            Optional<Pool> p = PoolService.findById(request.getPoolId());
            p.ifPresent(pool -> list.add(new Pair<>(request, pool)));
        });
        return list;
    }

    @Override
    public long getRequestCount(Pool pool) {
        List<Request> requests = getRequests(pool.getId());
        if (requests == null) return 0;
        return requests.stream().mapToLong(Request::getQuantity).sum();
    }

    @Override
    public Map<Integer, Long> getRequestsCounts(List<Pool> pools) {
        Map<Integer, Long> requestsCounts = new HashMap<>();
        pools.forEach(pool -> requestsCounts.put(pool.getId(), getRequestCount(pool)));
        return requestsCounts;
    }


}
