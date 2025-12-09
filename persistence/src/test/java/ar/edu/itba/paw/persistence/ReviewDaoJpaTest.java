package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.persistence.config.TestConfig;
import ar.edu.itba.paw.persistence.dao.ReviewDaoJpa;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import java.util.Optional;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
public class ReviewDaoJpaTest {

    private static final int NON_EXISTING_REVIEW_ID = 30;

    @Autowired
    private DataSource ds;

    @Autowired
    private ReviewDaoJpa reviewDao;

    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager em;

    private User reviewer;
    private Product product;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        Location location = new Location(3, "location3");
        reviewer = new User(3, "email3", "password3", "user3", "user3", location, false, true, "c", null, false, 0, null);
        User owner = new User(1, "email1", "password1", "user1", "user1", location, false, true, "a", null, false, 0, null);
        Company company = new Company(1, "company1", "address1", "companyemail1", "phone1", true, "cbu1", 1, owner);
        Category category = new Category(3, "category3", "icon3");
        product = new Product(3, "product3", "description3", 300, 3, company, category);
    }

    @Test
    @Rollback
    public void testCreate() {
        final Review review = reviewDao.create(reviewer, product, "Great product!", 5.0);
        em.flush();

        assertNotNull(review);
        assertEquals(3, JdbcTestUtils.countRowsInTable(jdbcTemplate, "reviews"));
        assertEquals("Great product!", review.getDescription());
        assertEquals(5.0, review.getRating(), 0.01);
        assertEquals(3, review.getReviewer().getId());
        assertEquals(3, review.getProduct().getId());
        assertNotNull(review.getCreatedAt());
    }

    @Test
    @Rollback
    public void testCreateWithLowRating() {
        final Review review = reviewDao.create(reviewer, product, "Not satisfied", 1.0);
        em.flush();

        assertNotNull(review);
        assertEquals(1.0, review.getRating(), 0.01);
    }

    @Test
    @Rollback
    public void testEdit() {
        reviewDao.edit(1, "Updated review description", 3.5);
        em.flush();

        final Optional<Review> updatedReview = reviewDao.findById(1);

        assertTrue(updatedReview.isPresent());
        assertEquals("Updated review description", updatedReview.get().getDescription());
        assertEquals(3.5, updatedReview.get().getRating(), 0.01);
    }

    @Test
    @Rollback
    public void testDelete() {
        final int initialCount = JdbcTestUtils.countRowsInTable(jdbcTemplate, "reviews");
        
        reviewDao.delete(1);
        em.flush();

        final int finalCount = JdbcTestUtils.countRowsInTable(jdbcTemplate, "reviews");
        assertEquals(initialCount - 1, finalCount);
        
        final Optional<Review> deletedReview = reviewDao.findById(1);
        assertFalse(deletedReview.isPresent());
    }

    @Test
    @Rollback
    public void testFindById() {
        final Optional<Review> review = reviewDao.findById(1);

        assertTrue(review.isPresent());
        assertEquals(1, review.get().getId());
        assertEquals("description1", review.get().getDescription());
        assertEquals(5.0, review.get().getRating(), 0.01);
        assertEquals(3, review.get().getReviewer().getId());
        assertEquals(3, review.get().getProduct().getId());
    }

    @Test
    @Rollback
    public void testFindByIdNonExisting() {
        final Optional<Review> review = reviewDao.findById(NON_EXISTING_REVIEW_ID);

        assertFalse(review.isPresent());
    }

    @Test
    @Rollback
    public void testFindByUserAndProduct() {
        final Optional<Review> review = reviewDao.findByUserAndProduct(3, 3);

        assertTrue(review.isPresent());
        assertEquals(3, review.get().getReviewer().getId());
        assertEquals(3, review.get().getProduct().getId());
    }

    @Test
    @Rollback
    public void testFindByUserAndProductNonExisting() {
        final Optional<Review> review = reviewDao.findByUserAndProduct(1, 1);

        assertFalse(review.isPresent());
    }

    @Test
    @Rollback
    public void testFilter() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("product_id", "3", QueryCondition.EQUALS, false);

        final Paginator<Review> reviews = reviewDao.filter(conditions, 0);

        assertEquals(2, reviews.getTotalItems());
        assertEquals(2, reviews.getList().size());

        for (Review review : reviews.getList()) {
            assertEquals(3, review.getProduct().getId());
        }
    }

    @Test
    @Rollback
    public void testFilterByReviewer() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("reviewer_id", "3", QueryCondition.EQUALS, false);

        final Paginator<Review> reviews = reviewDao.filter(conditions, 0);

        assertEquals(1, reviews.getTotalItems());
        
        final Review review = reviews.getList().getFirst();
        assertEquals(3, review.getReviewer().getId());
    }

    @Test
    @Rollback
    public void testFilterByRating() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("rating", "5", QueryCondition.EQUALS, false);

        final Paginator<Review> reviews = reviewDao.filter(conditions, 0);

        assertEquals(1, reviews.getTotalItems());
        
        final Review review = reviews.getList().getFirst();
        assertEquals(5.0, review.getRating(), 0.01);
    }

    @Test
    @Rollback
    public void testFilterByDescription() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("description", "description1", QueryCondition.ILIKE, false);

        final Paginator<Review> reviews = reviewDao.filter(conditions, 0);

        assertEquals(1, reviews.getTotalItems());
        
        final Review review = reviews.getList().getFirst();
        assertTrue(review.getDescription().toLowerCase().contains("description1"));
    }

    @Test
    @Rollback
    public void testMultipleReviewsForSameProduct() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("product_id", "3", QueryCondition.EQUALS, false);

        final Paginator<Review> reviews = reviewDao.filter(conditions, 0);

        assertEquals(2, reviews.getTotalItems());
        
        // Both reviews should be for product 3
        for (Review review : reviews.getList()) {
            assertEquals(3, review.getProduct().getId());
        }
    }

}

