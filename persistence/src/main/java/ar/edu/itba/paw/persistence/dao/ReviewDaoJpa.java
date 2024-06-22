package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.ReviewDao;
import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.db.Review;
import ar.edu.itba.paw.models.db.User;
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
public class ReviewDaoJpa implements ReviewDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Review create(final User reviewer, final Product product, final String description, final double rating) {
        final Review review = new Review(reviewer, product, description, rating, new Timestamp(System.currentTimeMillis()));
        entityManager.persist(review);
        return review;
    }

    @Override
    public void edit(int id, String description, double rating) {
        Review review = entityManager.find(Review.class, id);
        review.setDescription(description);
        review.setRating(rating);
    }

    @Override
    public void delete(int id) {
        Review review = entityManager.find(Review.class, id);
        entityManager.remove(review);
    }

    @Override
    public Optional<Review> findById(int id) {
        return Optional.ofNullable(entityManager.find(Review.class, id));
    }

    @Override
    public Optional<Review> findByUserAndProduct(final int userId, final int productId) {
        TypedQuery<Review> query = entityManager.createQuery("from Review where reviewer.id = :user_id and product.id = :product_id", Review.class);
        query.setParameter("user_id", userId);
        query.setParameter("product_id", productId);
        return query.getResultList().stream().findFirst();
    }

    @Override
    public Paginator<Review> filter(QueryArguments conditions, int page) {
        String query = "SELECT re.id FROM reviews re " + QueryBuilder.buildWhereQuery(conditions, false) + " ORDER BY created_at DESC, id DESC";
        Query paginatorQuery = entityManager.createNativeQuery(query);
        QueryBuilder.setParameters(paginatorQuery, conditions);

        long countResult = paginatorQuery.getResultList().size();

        return getReviewPaginator(page, paginatorQuery, (int) countResult);
    }

    private Paginator<Review> getReviewPaginator(int page, Query paginatorQuery, int countResult) {
        paginatorQuery.setFirstResult(page * Paginator.DEFAULT_PAGE_SIZE);
        paginatorQuery.setMaxResults(Paginator.DEFAULT_PAGE_SIZE);

        @SuppressWarnings("unchecked")
        List<Integer> paginatedIdsList = paginatorQuery.getResultList();

        TypedQuery<Review> query = entityManager.createQuery("from Review where id in :ids_list order by createdAt desc, id desc", Review.class);
        query.setParameter("ids_list", paginatedIdsList);

        return new Paginator<>(query.getResultList(), page, Paginator.DEFAULT_PAGE_SIZE, countResult);
    }

}
