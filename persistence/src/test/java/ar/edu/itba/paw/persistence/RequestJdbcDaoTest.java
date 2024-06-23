package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.persistence.config.TestConfig;
import ar.edu.itba.paw.persistence.dao.RequestDaoJpa;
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
public class RequestJdbcDaoTest {

    private static final int NON_EXISTING_REQUEST_ID = 30;

    @Autowired
    private DataSource ds;

    @Autowired
    private RequestDaoJpa requestDao;

    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager em;

    private User user;
    private Company company;
    private Product product;
    private Pool pool;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        user = new User(3, "email3", "password3", "user3", "user3", new Location(3, "location3"), true, "c", false, 0, null);
        company = new Company(1, "company1", "address1", "companyemail1", "phone1", true,"cbu1", 1, user);
        product = new Product(3, "product3", "description3", 300, 1, company, new Category(3, "category3", "icon3"));
        pool = new Pool(1, 100, Pool.Status.AVAILABLE, 10, 20, product, new Location(1, "location1"), null);
    }

    @Test
    public void testCreate() {
        final Request request = requestDao.create(10, user, pool);
        em.flush();

        assertNotNull(request);
        assertEquals(7, JdbcTestUtils.countRowsInTable(jdbcTemplate, "requests"));
    }

}
