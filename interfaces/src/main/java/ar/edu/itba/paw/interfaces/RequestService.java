package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Request;
import java.util.Optional;

public interface RequestService {

    Request create(final long quantity, final long customerId, final long poolId);

    Optional<Request> findById(final long id);
}
