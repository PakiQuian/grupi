package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Request;
import ar.edu.itba.paw.models.Request;
import ar.edu.itba.paw.models.Request;

import java.util.List;
import java.util.Optional;

public interface RequestDao {

    Request create(final long quantity, final long customerId, final long poolId);
    public List<Request> getRequests(final long poolId);

    Optional<Request> findById(final long id);
    boolean delete(final long requestId);

    boolean update(final long requestId, final long quantity);
}
