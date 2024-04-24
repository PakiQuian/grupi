package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Request;

import java.util.List;
import java.util.Optional;

public interface RequestService {

    Request create(final int quantity, final int customerId, final int poolId);

    List<Request> getRequests(final int poolId);

    Optional<Request> findById(final int id);

    boolean delete(final long requestId);

    boolean update(final long requestId, final long quantity);

}
