package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.RequestDao;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.persistence.querybuilder.QueryBuilder;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

@Repository
public class RequestDaoJpa implements RequestDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Request create(int quantity, User user, Pool pool) {
        final Request request = new Request(quantity, Request.Status.PENDING, user, pool);
        entityManager.persist(request);
        return request;
    }

    @Override
    public void edit(int id, int quantity, Integer documentId) {
        Request request = entityManager.find(Request.class, id);
        request.setQuantity(quantity);
        request.setDocumentId(documentId);
        entityManager.merge(request);
    }

    @Override
    public void delete(int id) {
        Request request = entityManager.find(Request.class, id);
        entityManager.remove(request);
    }

    @Override
    public void setStatus(int id, Request.Status status) {
        Request request = entityManager.find(Request.class, id);
        request.setStatus(status);
        entityManager.merge(request);
    }

    @Override
    public Optional<Request> findById(int id) {
        return Optional.ofNullable(entityManager.find(Request.class, id));
    }

    @Override
    public Optional<Request> findByUserAndPool(int userId, int poolId) {
        TypedQuery<Request> query = entityManager.createQuery("from Request where user.id = :user_id and pool.id = :pool_id", Request.class);
        query.setParameter("user_id", userId);
        query.setParameter("pool_id", poolId);
        return query.getResultList().stream().findFirst();
    }

    @Override
    public List<Request> getAll() {
        return entityManager.createQuery("from Request", Request.class).getResultList();
    }

    @Override
    public List<Request> filter(QueryArguments conditions) {
        TypedQuery<Request> query = entityManager.createQuery("from Request " + QueryBuilder.buildWhereQuery(conditions, false), Request.class);
        QueryBuilder.setParameters(query, conditions);
        return query.getResultList();
    }

}
