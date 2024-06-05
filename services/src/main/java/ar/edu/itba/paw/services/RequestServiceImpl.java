package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.RequestDao;
import ar.edu.itba.paw.interfaces.service.RequestService;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class RequestServiceImpl implements RequestService {

    private final RequestDao requestDao;

    @Autowired
    public RequestServiceImpl(final RequestDao requestDao) {
        this.requestDao = requestDao;
    }

    @Transactional
    @Override
    public Request create(final int quantity, final User user, final Pool pool) {
        return requestDao.create(quantity, user, pool);
    }

    @Transactional
    @Override
    public void edit(final int id, final int quantity, final Integer documentId) {
        requestDao.edit(id, quantity, documentId);
    }

    @Transactional
    @Override
    public void delete(final int id) {
        requestDao.delete(id);
    }

    @Transactional
    @Override
    public void setStatus(final int id, final Request.Status status) {
        final Optional<Request> request = requestDao.findById(id);
        request.ifPresent(value -> requestDao.setStatus(id, status));
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Request> findById(final int id) {
        return requestDao.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Request> findByUserAndPool(final int userId, final int poolId) {
        return requestDao.findByUserAndPool(userId, poolId);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Request> getAll() {
        return requestDao.getAll();
    }

    @Transactional(readOnly = true)
    @Override
    public Paginator<Request> filter(QueryArguments conditions, int page, String orderBy, boolean desc) {
        return requestDao.filter(conditions, page, orderBy, desc);
    }

}
