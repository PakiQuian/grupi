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

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import javax.transaction.Transactional;

import java.util.Optional;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
public class ReviewJdbcDaoTest {

    private static final int NON_EXISTING_REVIEW_ID = 30;

    @Autowired
    private DataSource ds;

    @Autowired
    private ReviewDaoJpa reviewDao;

    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager em;

    private User user;

    private Product product;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        user = new User(3, "email3", "password3", "user3", "user3", new Location(3, "location3"), true, "c", false, 0, null);
        User company_user = new User(1, "email1", "password1", "user1", "user1", new Location(1, "location1"), true, "a", false, 0, null);
        product = new Product(3, "product3", "description3", 300, 1, new Company(1, "company1", "address1", "companyemail1", "phone1", true,"cbu1", 1, company_user), new Category(3, "category3", "icon3"));
    }

    @Test
    @Rollback
    public void testCreate() {
        final Review review = reviewDao.create(user, product, "description3", 3);
        em.flush();

        assertNotNull(review);
        assertEquals(3, JdbcTestUtils.countRowsInTable(jdbcTemplate, "reviews"));
    }

    @Test
    @Rollback
    public void testEdit() {
        reviewDao.edit(1, "description3", 3);
        em.flush();

        final Optional<Review> review = reviewDao.findById(1);

        assertTrue(review.isPresent());
        assertEquals("description3", review.get().getDescription());
        assertEquals(3, review.get().getRating(), 0);
    }

    @Test
    @Rollback
    public void testDelete() {
        reviewDao.delete(1);
        em.flush();

        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "reviews"));
    }

    @Test
    @Rollback
    public void testFindById() {
        final Optional<Review> review = reviewDao.findById(1);

        assertTrue(review.isPresent());
        assertEquals(1, review.get().getId());
        assertEquals("description1", review.get().getDescription());
        assertEquals(5, review.get().getRating(), 0);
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
        assertEquals(1, review.get().getId());
        assertEquals("description1", review.get().getDescription());
        assertEquals(5, review.get().getRating(), 0);
        assertEquals(3, review.get().getReviewer().getId());
        assertEquals(3, review.get().getProduct().getId());
    }

    @Test
    @Rollback
    public void testFilter() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("reviewer_id", 3, QueryCondition.EQUALS, false);

        final Paginator<Review> paginator = reviewDao.filter(conditions, 0);

        assertEquals(1, paginator.getTotalItems());
        assertEquals(1, paginator.getList().size());

        final Review review = paginator.getList().getFirst();

        assertEquals(1, review.getId());
        assertEquals("description1", review.getDescription());
        assertEquals(5, review.getRating(), 0);
        assertEquals(3, review.getReviewer().getId());
        assertEquals(3, review.getProduct().getId());
    }

}
