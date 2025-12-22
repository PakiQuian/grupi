package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;

import java.util.Optional;

public interface RequestService {

    Request create(final int quantity, final User user, final String poolUri);

    void edit(final int id, final Integer quantity, final String status, final String downPaymentUri, final String finalPaymentUri);

    void delete(final int id);

    Request.Status setStatus(final int id, final Request.Status status);

    Optional<Request> findById(final int id);

    Optional<Request> findFinishedByProductAndUser(final int productId, final int userId);

    Optional<Request> findByCompanyAndUser(final int companyId, final int userId);

    Paginator<Request> filter(final String search, final Integer companyId, final Integer productId, final String poolStatusStr, final String requestStatusStr, final Integer poolId, final Integer userId, final int page, final String orderBy, final boolean desc);

    // Validation methods to avoid lazy loading issues
    boolean canDeleteRequest(final int requestId, final int userId);

    boolean canUpdateRequestQuantity(final int requestId);

    boolean canChangeRequestStatus(final int requestId, final Request.Status newStatus);

    boolean isRequestOwner(final int requestId, final int userId);

    boolean isRequestPoolOwner(final int requestId, final int userId);

    boolean canAccessRequestReceipt(final int requestId, final int userId, final Integer companyId);

    boolean isSameDocument(final int requestId, final String documentUri, final boolean isDownPayment);

}
