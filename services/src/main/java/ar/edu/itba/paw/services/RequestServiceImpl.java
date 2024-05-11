package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.RequestDao;
import ar.edu.itba.paw.interfaces.service.RequestService;
import ar.edu.itba.paw.models.Request;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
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
    public Request create(final int quantity, final int customerId, final int poolId, final boolean active) {
        return requestDao.create(quantity, customerId, poolId, active);
    }

    @Override
    public void edit(final int id, final long quantity) {
        requestDao.edit(id, quantity);
    }

    @Override
    public void delete(final int id) {
        requestDao.delete(id);
    }

    @Override
    public Optional<Request> findById(final int id) {
        return requestDao.findById(id);
    }

    @Override
    public Optional<Request> findByUserAndPool(final int userId, final int poolId) {
        return requestDao.findByUserAndPool(userId, poolId);
    }

    @Override
    public List<Request> getAll() {
        return requestDao.getAll();
    }

    @Override
    public List<Request> filter(final HashMap<String, Object> conditions) {
        return requestDao.filter(conditions);
    }

    @Override
    public void toggleActive(final int id) {
        final Optional<Request> request = requestDao.findById(id);
        request.ifPresent(value -> requestDao.setActive(id, !value.isActive()));
    }


}
