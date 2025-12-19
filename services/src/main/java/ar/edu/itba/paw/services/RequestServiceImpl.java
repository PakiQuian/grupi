package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.RequestDao;
import ar.edu.itba.paw.interfaces.exception.RequestNotFoundException;
import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.interfaces.service.RequestService;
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

    private final EmailService emailService;

    @Autowired
    public RequestServiceImpl(final RequestDao requestDao, final EmailService emailService) {
        this.requestDao = requestDao;
        this.emailService = emailService;
    }

    @Transactional
    @Override
    public Request create(final int quantity, final User user, final Pool pool) {
        final Request request = requestDao.create(quantity, user, pool);
        emailService.sendRequestMadeEmail(request, LocaleContextHolder.getLocale());
        return request;
    }

    @Transactional
    @Override
    public Request edit(final int id, final int quantity) {
        final Request request = requestDao.findById(id).orElseThrow(RequestNotFoundException::new);
        requestDao.edit(id, quantity, request.getDownPaymentDocumentId(), request.getFinalPaymentDocumentId());
        return request;
    }

    @Transactional
    @Override
    public Request uploadDownPaymentReceipt(final int id, final int documentId) {
        final Request request = requestDao.findById(id).orElseThrow(RequestNotFoundException::new);
        requestDao.edit(id, request.getQuantity(), documentId, request.getFinalPaymentDocumentId());
        return request;
    }

    @Transactional
    @Override
    public Request uploadFinalPaymentReceipt(final int id, final int documentId) {
        final Request request = requestDao.findById(id).orElseThrow(RequestNotFoundException::new);
        requestDao.edit(id, request.getQuantity(), request.getDownPaymentDocumentId(), documentId);
        return request;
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

    @Override
    public Optional<Request> findByPayment(final int paymentId) {
        return requestDao.findByPayment(paymentId);
    }

    @Transactional(readOnly = true)
    @Override
    public Paginator<Request> filter(
            final String search,
            final Integer companyId,
            final Integer productId,
            final String poolStatusStr,
            final String requestStatusStr,
            final Integer poolId,
            final Integer userId,
            int page,
            String orderBy,
            boolean desc
    ) {
        return requestDao.filter(
                search,
                companyId,
                productId,
                poolStatusStr,
                requestStatusStr,
                poolId,
                userId,
                page,
                orderBy,
                desc
        );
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
