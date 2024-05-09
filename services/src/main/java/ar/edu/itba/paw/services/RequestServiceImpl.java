package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.RequestDao;
import ar.edu.itba.paw.interfaces.service.RequestService;
import ar.edu.itba.paw.models.Request;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RequestServiceImpl implements RequestService {

    private final RequestDao requestDao;

    @Autowired
    public RequestServiceImpl(final RequestDao requestDao) {
        this.requestDao = requestDao;
    }

    @Override
    public Request create(final int quantity, final int customerId, final int poolId) {
        return requestDao.create(quantity, customerId, poolId);
    }

    @Override
    public Optional<Request> findById(final int id) {
        return requestDao.findById(id);
    }

    @Override
    public List<Request> getRequests(final int poolId) {
        return requestDao.getRequests(poolId);
    }

    @Override
    public List<Request> getRequestsWithUsers(final int poolId) {
        return requestDao.getRequestsWithUsers(poolId);
    }

    @Override
    public void delete(final int id) {
        requestDao.delete(id);
    }

    @Override
    public void edit(final int id, final long quantity) {
        requestDao.edit(id, quantity);
    }

    @Override
    public List<Request> getRequestsByUser(final int userId) {
        return requestDao.getRequestsByUser(userId);
    }

    @Override
    public Request getRequestsByUserFromProduct(final int userId, final int productId) {
        return requestDao.getRequestsByUserFromProduct(userId, productId);
    }


}
