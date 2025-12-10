package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.ProductDao;
import ar.edu.itba.paw.models.db.Category;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.persistence.querybuilder.QueryBuilder;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

@Repository
public class ProductDaoJpa implements ProductDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Product create(String name, String description, double price, int documentId, Company company, Category category) {
        final Product product = new Product(name, description, price, documentId, company, category);
        entityManager.persist(product);
        return product;
    }

    @Override
    public void edit(int id, String name, String description, double price, int documentId, Category category) {
        Product product = entityManager.find(Product.class, id);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setDocumentId(documentId);
        product.setCategory(category);
    }

    @Override
    public void delete(int id) {
        Product product = entityManager.find(Product.class, id);
        product.setActive(false);
    }

    @Override
    public Optional<Product> findById(int id) {
        return Optional.ofNullable(entityManager.find(Product.class, id));
    }

    @Override
    public List<Product> getAllFromCompany(int id) {
        String queryString = "from Product p where p.company.id = :companyId order by name";
        TypedQuery<Product> query = entityManager.createQuery(queryString, Product.class);
        query.setParameter("companyId", id);
        return query.getResultList();
    }

    @Override
    public List<Product> getAllFromRequest(final Integer userId) {
        String queryString = "from Product p where exists (from Request r where r.pool.product.id = p.id" +
                (userId != null ? " and r.user.id = :userId" : "") + ") " +
                "order by name";
        TypedQuery<Product> query = entityManager.createQuery(queryString, Product.class);
        if (userId != null) {
            query.setParameter("userId", userId);
        }
        return query.getResultList();
    }

    @Override
    public Paginator<Product> filter(QueryArguments conditions, int page, String orderBy, boolean desc) {
        String query = "SELECT id FROM (" +
                "   SELECT id, name, description, price, company_id, document_id, category_id, active," +
                "   (SELECT COALESCE(AVG(r.rating), 0) AS rating FROM reviews r WHERE r.product_id = p.id) FROM products p" +
                ") products " +
                QueryBuilder.buildWhereQuery(conditions, false) +
                QueryBuilder.buildOrderByQuery(orderBy, desc);
        Query paginatorQuery = entityManager.createNativeQuery(query);
        QueryBuilder.setParameters(paginatorQuery, conditions);

        long countResult = paginatorQuery.getResultList().size();

        return getProductPaginator(page, paginatorQuery, (int) countResult, orderBy, desc);
    }

    private Paginator<Product> getProductPaginator(int page, Query paginatorQuery, int countResult, String orderBy, boolean desc) {
        paginatorQuery.setFirstResult(page * Paginator.DEFAULT_PAGE_SIZE);
        paginatorQuery.setMaxResults(Paginator.DEFAULT_PAGE_SIZE);

        @SuppressWarnings("unchecked")
        List<Integer> paginatedIdsList = paginatorQuery.getResultList();

        String orderedQuery = "from Product where id in :ids_list" + QueryBuilder.buildOrderByQuery(orderBy, desc);
        TypedQuery<Product> query = entityManager.createQuery(orderedQuery, Product.class);
        query.setParameter("ids_list", paginatedIdsList);

        return new Paginator<>(query.getResultList(), page, Paginator.DEFAULT_PAGE_SIZE, countResult);
    }

}
