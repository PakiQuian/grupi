package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.RequestDao;
import ar.edu.itba.paw.interfaces.service.DocumentService;
import ar.edu.itba.paw.interfaces.service.RequestService;
import ar.edu.itba.paw.models.db.Document;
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

    private final DocumentService documentService;

    @Autowired
    public RequestServiceImpl(final RequestDao requestDao, final DocumentService documentService) {
        this.requestDao = requestDao;
        this.documentService = documentService;
    }

    @Transactional
    @Override
    public Request create(final int quantity, final User user, final Pool pool) {
        return requestDao.create(quantity, user, pool);
    }

    @Transactional
    @Override
    public Request edit(final int id, final int quantity) {
        final Request request = requestDao.findById(id).orElseThrow();
        requestDao.edit(id, quantity, request.getDocumentId());
        return request;
    }

    @Transactional
    @Override
    public Request uploadReceipt(final int id, final String receiptName, final String receiptFileType, final byte[] receiptBytes) {
        final Request request = requestDao.findById(id).orElseThrow();
        final Document document = documentService.create(receiptName, receiptFileType, receiptBytes);
        requestDao.edit(id, request.getQuantity(), document.getId());
        return request;
    }

    @Transactional
    @Override
    public void delete(final int id) {
        requestDao.delete(id);
    }

    @Transactional
    @Override
    public Request.Status setStatus(final int id, final Request.Status status) {
        final Request.Status oldStatus = requestDao.findById(id).orElseThrow().getStatus();
        requestDao.setStatus(id, status);
        return oldStatus;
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
