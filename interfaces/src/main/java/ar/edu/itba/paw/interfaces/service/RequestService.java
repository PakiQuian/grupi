package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;

import java.util.List;
import java.util.Optional;

public interface RequestService {

    Request create(final int quantity, final User user, final Pool pool);

    Request edit(final int id, final int quantity);

    Request uploadDownPaymentReceipt(final int id, final String receiptName, final String receiptFileType, final byte[] receiptBytes);

    Request uploadFinalPaymentReceipt(final int id, final String receiptName, final String receiptFileType, final byte[] receiptBytes);

    void delete(final int id);

    Request.Status setStatus(final int id, final Request.Status status);

    Optional<Request> findById(final int id);

    Optional<Request> findByUserAndPool(final int userId, final int poolId);

    List<Request> getAll();

    Paginator<Request> filter(QueryArguments conditions, int page, String orderBy, boolean desc);

}
