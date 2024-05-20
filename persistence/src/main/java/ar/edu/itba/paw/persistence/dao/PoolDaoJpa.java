package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.PoolDao;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.Pool;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.utils.Paginator;
import ar.edu.itba.paw.models.utils.QueryArguments;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.util.ArrayList;
import java.util.Optional;

@Repository
public class PoolDaoJpa implements PoolDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Pool create(int minQuantity, Product product, Location location) {
        final Pool pool = new Pool(minQuantity, Pool.Status.WAITING, product, location);
        entityManager.persist(pool);
        return pool;
    }

    @Override
    public void edit(int id, int minQuantity) {
        // TODO: Implement
    }

    @Override
    public void setStatus(int id, int status) {
        // TODO: Implement
    }

    @Override
    public Optional<Pool> findById(int id) {
        return Optional.ofNullable(entityManager.find(Pool.class, id));
    }

    @Override
    public Paginator<Pool> getAll(int page) {
        TypedQuery<Pool> query = entityManager.createQuery("from Pool", Pool.class);
        query.setFirstResult(page * Paginator.DEFAULT_PAGE_SIZE);
        query.setMaxResults(Paginator.DEFAULT_PAGE_SIZE);

        Query queryTotal = entityManager.createQuery("select count(p.id) from Pool p");
        long countResult = (long) queryTotal.getSingleResult();
        return new Paginator<>(query.getResultList(), page, Paginator.DEFAULT_PAGE_SIZE, (int) countResult);
    }

    @Override
    public Paginator<Pool> filter(QueryArguments conditions, int page) {
        // TODO: Implement
        return new Paginator<>(new ArrayList<>(), 0, 0, 0);
    }

}
