package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.ProductDao;
import ar.edu.itba.paw.models.db.Category;
import ar.edu.itba.paw.models.db.Company;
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
public class ProductDaoJpa implements ProductDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Product create(String name, String description, double price, int imageId, Company company, Category category) {
        final Product product = new Product(name, description, price, imageId, company, category);
        entityManager.persist(product);
        return product;
    }

    @Override
    public void edit(int id, String name, String description, double price, int categoryId, int imageId) {
        // TODO: Implement
    }

    @Override
    public void delete(int id) {
        // TODO: Implement
    }

    @Override
    public Optional<Product> findById(int id) {
        return Optional.ofNullable(entityManager.find(Product.class, id));
    }

    @Override
    public Paginator<Product> getAll(int page) {
        TypedQuery<Product> query = entityManager.createQuery("from Product", Product.class);
        query.setFirstResult(page * Paginator.DEFAULT_PAGE_SIZE);
        query.setMaxResults(Paginator.DEFAULT_PAGE_SIZE);

        Query queryTotal = entityManager.createQuery("select count(p.id) from Product p");
        int countResult = (int) queryTotal.getSingleResult();

        return new Paginator<>(query.getResultList(), page, Paginator.DEFAULT_PAGE_SIZE, countResult);
    }

    @Override
    public Paginator<Product> filter(QueryArguments conditions, int page) {
        // TODO: Implement
        return new Paginator<>(new ArrayList<>(), 0, 0, 0);
    }

}
