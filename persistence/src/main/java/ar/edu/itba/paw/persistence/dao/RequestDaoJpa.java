package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.RequestDao;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Request;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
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
    public void edit(int id, int quantity, Integer downPaymentDocumentId, Integer finalPaymentDocumentId) {
        Request request = entityManager.find(Request.class, id);
        request.setQuantity(quantity);
        request.setDownPaymentDocumentId(downPaymentDocumentId);
        request.setFinalPaymentDocumentId(finalPaymentDocumentId);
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
    public Paginator<Request> filter(final String search, final Integer companyId, final Integer productId, final String poolStatusStr, final String requestStatusStr, final Integer poolId, final Integer userId, final int page, final String orderBy, final boolean desc) {
        String query = "SELECT r.id FROM (" +
                "    SELECT id, status, quantity, down_payment_document_id, final_payment_document_id, user_id, pool_id, (" +
                "        SELECT (r.quantity * pr.price) FROM pools p" +
                "        JOIN products pr ON p.product_id = pr.id WHERE r.pool_id = p.id" +
                "    ) AS total FROM requests r" +
                ") r JOIN pools pool ON r.pool_id = pool.id " +
                "JOIN products product ON pool.product_id = product.id " +
                QueryBuilder.buildWhereQuery(conditions, false) +
                QueryBuilder.buildOrderByQuery(orderBy, desc);
        Query paginatorQuery = entityManager.createNativeQuery(query);
        QueryBuilder.setParameters(paginatorQuery, conditions);

        long countResult = paginatorQuery.getResultList().size();

        return getRequestPaginator(page, paginatorQuery, (int) countResult, orderBy, desc);
    }

    private Paginator<Request> getRequestPaginator(int page, Query paginatorQuery, int countResult, String orderBy, boolean desc) {
        if (page >= 0) {
            paginatorQuery.setFirstResult(page * Paginator.DEFAULT_PAGE_SIZE);
            paginatorQuery.setMaxResults(Paginator.DEFAULT_PAGE_SIZE);
        }

        @SuppressWarnings("unchecked")
        List<Integer> paginatedIdsList = paginatorQuery.getResultList();

        String orderedQuery = "from Request r where id in :ids_list" + QueryBuilder.buildOrderByQuery(orderBy, desc);
        TypedQuery<Request> query = entityManager.createQuery(orderedQuery, Request.class);
        query.setParameter("ids_list", paginatedIdsList);

        return new Paginator<>(query.getResultList(), page, Paginator.DEFAULT_PAGE_SIZE, countResult);
    }

}
