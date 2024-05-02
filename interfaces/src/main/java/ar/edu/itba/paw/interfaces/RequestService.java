package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Pool;
import ar.edu.itba.paw.models.Request;
import utils.Pair;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface RequestService {

    Request create(final int quantity, final int customerId, final int poolId);

    List<Request> getRequests(final int poolId);

    Optional<Request> findById(final int id);

    void delete(final int id);

    void edit(final int id, final long quantity);

    List<Request> getRequestsByUser(final int userId);

    Request getRequestsByUserFromProduct(final int userId, final int productId);

    List<Pair<Request, Pool>> getRequestsByUserWithPool(int userId);

     long getRequestCount(Pool pool);


     Map<Integer, Long> getRequestsCounts(List<Pool> pools);
}
