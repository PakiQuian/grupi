package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.persistence.config.TestConfig;
import ar.edu.itba.paw.persistence.dao.ReviewDaoJpa;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import javax.transaction.Transactional;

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
    public void testCreate() {
        final Review review = reviewDao.create(user, product, "description3", 3);
        em.flush();

        assertNotNull(review);
        assertEquals(3, JdbcTestUtils.countRowsInTable(jdbcTemplate, "reviews"));
    }

}
