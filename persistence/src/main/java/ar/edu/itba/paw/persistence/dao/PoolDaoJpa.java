package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.PoolDao;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.persistence.querybuilder.QueryBuilder;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class PoolDaoJpa implements PoolDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Pool create(int minQuantity, int downPayment, double price, Product product, Location location) {
        final Pool pool = new Pool(minQuantity, Pool.Status.AVAILABLE, downPayment, price, product, location, new Timestamp(System.currentTimeMillis()));
        entityManager.persist(pool);
        return pool;
    }

    @Override
    public void edit(int id, int minQuantity) {
        Pool pool = entityManager.find(Pool.class, id);
        pool.setMinQuantity(minQuantity);
    }

    @Override
    public void setStatus(int id, Pool.Status status) {
        Pool pool = entityManager.find(Pool.class, id);
        pool.setStatus(status);
    }

    @Override
    public Optional<Pool> findById(int id) {
        return Optional.ofNullable(entityManager.find(Pool.class, id));
    }

    @Override
    public Paginator<Pool> getAll(int page) {
        Query paginatorQuery = entityManager.createNativeQuery("SELECT p.id FROM pools p");

        long countResult = paginatorQuery.getResultList().size();

        return getPoolPaginator(page, Paginator.DEFAULT_PAGE_SIZE, paginatorQuery, (int) countResult, "id", true);
    }

    @Override
    public Paginator<Pool> filter(QueryArguments conditions, int page, String orderBy, boolean desc) {
        return filter(conditions, page, Paginator.DEFAULT_PAGE_SIZE, orderBy, desc);
    }

    @Override
    public Paginator<Pool> filter(QueryArguments conditions, int page, int pageSize, String orderBy, boolean desc) {
        String query = "SELECT p.id FROM (" +
                "    SELECT id, min_quantity, status, created_at, down_payment, price, product_id, location_id," +
                "    (SELECT COALESCE(SUM(r.quantity), 0) FROM requests r WHERE r.pool_id = p.id AND (r.status = 0 OR r.status = 1 OR r.status = 3)) AS productsRequestedCount FROM pools p" +
                ") p JOIN (" +
                "    SELECT id, name, description, price, active, document_id, company_id, category_id," +
                "    (SELECT COALESCE(AVG(r.rating), 0) FROM reviews r WHERE r.product_id = p.id) rating FROM products p" +
                ") product ON p.product_id = product.id" +
                QueryBuilder.buildWhereQuery(conditions, false) +
                QueryBuilder.buildOrderByQuery(orderBy, desc);
        Query paginatorQuery = entityManager.createNativeQuery(query);
        QueryBuilder.setParameters(paginatorQuery, conditions);

        long countResult = paginatorQuery.getResultList().size();

        return getPoolPaginator(page, pageSize, paginatorQuery, (int) countResult, orderBy, desc);
    }

    private Paginator<Pool> getPoolPaginator(int page, int pageSize, Query paginatorQuery, int countResult, String orderBy, boolean desc) {
        paginatorQuery.setFirstResult(page * pageSize);
        paginatorQuery.setMaxResults(pageSize);

        @SuppressWarnings("unchecked")
        List<Integer> paginatedIdsList = paginatorQuery.getResultList();

        String orderedQuery = "from Pool p where id in :ids_list" + QueryBuilder.buildOrderByQuery(orderBy, desc);
        TypedQuery<Pool> query = entityManager.createQuery(orderedQuery, Pool.class);
        query.setParameter("ids_list", paginatedIdsList);

        return new Paginator<>(query.getResultList(), page, Paginator.DEFAULT_PAGE_SIZE, countResult);
    }

}
