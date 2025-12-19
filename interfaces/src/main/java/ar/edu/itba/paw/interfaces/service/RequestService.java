package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;

import java.util.Optional;

public interface RequestService {

    Request create(final int quantity, final User user, final Pool pool);

    Request edit(final int id, final int quantity);

    Request uploadDownPaymentReceipt(final int id, final int documentId);

    Request uploadFinalPaymentReceipt(final int id, final int documentId);

    void delete(final int id);

    Request.Status setStatus(final int id, final Request.Status status);

    Optional<Request> findById(final int id);

    Optional<Request> findByUserAndPool(final int userId, final int poolId);

    Optional<Request> findByPayment(final int paymentId);

    Paginator<Request> filter(final String search, final Integer companyId, final Integer productId, final String poolStatusStr, final String requestStatusStr, final Integer poolId, final Integer userId, final int page, final String orderBy, final boolean desc);

}
