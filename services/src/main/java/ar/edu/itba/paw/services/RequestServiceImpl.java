package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.RequestDao;
import ar.edu.itba.paw.interfaces.exception.DocumentNotFoundException;
import ar.edu.itba.paw.interfaces.exception.InvalidDocumentVisibilityException;
import ar.edu.itba.paw.interfaces.exception.PoolNotFoundException;
import ar.edu.itba.paw.interfaces.exception.RequestNotFoundException;
import ar.edu.itba.paw.interfaces.service.DocumentService;
import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.interfaces.service.PoolService;
import ar.edu.itba.paw.interfaces.service.RequestService;
import ar.edu.itba.paw.models.db.Document;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;

@Service
public class RequestServiceImpl implements RequestService {

    private final RequestDao requestDao;
    private final PoolService poolService;
    private final DocumentService documentService;
    private final EmailService emailService;

    @Autowired
    public RequestServiceImpl(final RequestDao requestDao, final PoolService poolService, final DocumentService documentService, final EmailService emailService) {
        this.requestDao = requestDao;
        this.poolService = poolService;
        this.documentService = documentService;
        this.emailService = emailService;
    }

    @Transactional
    @Override
    public Request create(final int quantity, final User user, final String poolUri) {
        final int poolId = extractIdFromUri(poolUri);
        final Pool pool = poolService.findById(poolId).orElseThrow(PoolNotFoundException::new);
        final Request request = requestDao.create(quantity, user, pool);
        emailService.sendRequestMadeEmail(request, LocaleContextHolder.getLocale());
        return request;
    }

    @Transactional
    @Override
    public Request edit(final int id, final int quantity) {
        final Request request = requestDao.findById(id).orElseThrow(RequestNotFoundException::new);
        requestDao.edit(id, quantity, request.getDownPayment(), request.getFinalPayment());
        return request;
    }

    @Transactional
    @Override
    public void uploadDownPaymentReceipt(final int id, final Document downPayment) {
        final Request request = requestDao.findById(id).orElseThrow(RequestNotFoundException::new);
        if (downPayment != null && downPayment.isPublic()) {
            throw new InvalidDocumentVisibilityException();
        }
        requestDao.edit(id, request.getQuantity(), downPayment, request.getFinalPayment());
    }

    @Transactional
    @Override
    public void uploadFinalPaymentReceipt(final int id, final Document finalPayment) {
        final Request request = requestDao.findById(id).orElseThrow(RequestNotFoundException::new);
        if (finalPayment != null && finalPayment.isPublic()) {
            throw new InvalidDocumentVisibilityException();
        }
        requestDao.edit(id, request.getQuantity(), request.getDownPayment(), finalPayment);
    }

    @Transactional
    @Override
    public void delete(final int id) {
        final Request request = requestDao.findById(id).orElseThrow(RequestNotFoundException::new);
        emailService.sendRequestDeletedEmail(request, LocaleContextHolder.getLocale());
        requestDao.delete(id);
    }

    @Transactional
    @Override
    public Request.Status setStatus(final int id, final Request.Status status) {
        final Request request = requestDao.findById(id).orElseThrow(RequestNotFoundException::new);
        final Request.Status oldStatus = request.getStatus();
        requestDao.setStatus(id, status);

        switch (status) {
            case ACCEPTED: {
                preloadPoolRequests(request.getPool());
                emailService.sendRequestAcceptedEmail(request, LocaleContextHolder.getLocale());
            }
            break;

            case REJECTED: {
                emailService.sendRequestRejectedEmail(request, LocaleContextHolder.getLocale());
            }
            break;

            case DELIVERED: {
                emailService.sendRequestDeliveredEmail(request, LocaleContextHolder.getLocale());
            }
            break;
        }

        return oldStatus;
    }

    @Transactional
    @Override
    public void patchRequest(final int id, final Integer quantity, final String status, final String downPaymentUri, final String finalPaymentUri) {
        final Request request = requestDao.findById(id).orElseThrow(RequestNotFoundException::new);

        if (quantity != null) {
            requestDao.edit(id, quantity, request.getDownPayment(), request.getFinalPayment());
        }

        if (status != null) {
            final Request.Status newStatus = Request.Status.valueOf(status);
            setStatus(id, newStatus);
        }

        if (downPaymentUri != null) {
            final int documentId = extractIdFromUri(downPaymentUri);
            final Document downPayment = documentService.findById(documentId).orElseThrow(DocumentNotFoundException::new);
            if (downPayment.isPublic()) {
                throw new InvalidDocumentVisibilityException();
            }
            requestDao.edit(id, request.getQuantity(), downPayment, request.getFinalPayment());
        }

        if (finalPaymentUri != null) {
            final int documentId = extractIdFromUri(finalPaymentUri);
            final Document finalPayment = documentService.findById(documentId).orElseThrow(DocumentNotFoundException::new);
            if (finalPayment.isPublic()) {
                throw new InvalidDocumentVisibilityException();
            }
            requestDao.edit(id, request.getQuantity(), request.getDownPayment(), finalPayment);
        }
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Request> findById(final int id) {
        return requestDao.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Request> findFinishedByProductAndUser(final int productId, final int userId) {
        return requestDao.findFinishedByProductAndUser(productId, userId);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<Request> findByCompanyAndUser(final int companyId, final int userId) {
        return requestDao.findByCompanyAndUser(companyId, userId);
    }

    @Override
    public Optional<Request> findByPayment(final int paymentId) {
        return requestDao.findByPayment(paymentId);
    }

    @Transactional(readOnly = true)
    @Override
    public Paginator<Request> filter(final String search, final Integer companyId, final Integer productId, final String poolStatusStr, final String requestStatusStr, final Integer poolId, final Integer userId, final int page, final String orderBy, final boolean desc) {
        return requestDao.filter(search, companyId, productId, poolStatusStr, requestStatusStr, poolId, userId, page, orderBy, desc);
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
            throw new IllegalArgumentException("URI cannot be null or empty");
        }
        String[] parts = uri.split("/");
        String lastPart = parts[parts.length - 1];
        try {
            return Integer.parseInt(lastPart);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid URI format: last segment must be a number");
        }
    }

}
