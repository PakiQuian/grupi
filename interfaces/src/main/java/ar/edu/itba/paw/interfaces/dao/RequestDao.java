package ar.edu.itba.paw.interfaces.dao;

import ar.edu.itba.paw.models.Request;

import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public interface RequestDao {

    Request create(final int quantity, final int customerId, final int poolId);

    void edit(final int id, final long quantity);

    void delete(final int id);

    Optional<Request> findById(final int id);

    Optional<Request> findByUserAndPool(final int userId, final int poolId);

    List<Request> getAll();

    List<Request> filter(final HashMap<String, Object> conditions);

    void setDelivered(final int id, final boolean active);

    void accept(final int id);

    void reject(final int id);

}
