package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.persistence.config.TestConfig;
import ar.edu.itba.paw.persistence.dao.ProductDaoJpa;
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
public class ProductJdbcDaoTest {

    private static final int NON_EXISTING_PRODUCT_ID = 30;

    @Autowired
    private DataSource ds;

    @Autowired
    private ProductDaoJpa productDao;

    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager em;

    private User user;
    private Company company;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        user = new User(3, "email3", "password3", "user3", "user3", new Location(3, "location3"), true, "c", false, 0, null);
        company = new Company(1, "company1", "address1", "companyemail1", "phone1", true,"cbu1", 1, user);
    }

    @Test
    public void testCreate() {
        final Product product = productDao.create("product5", "description3", 300, 1, company, new Category(3, "category3", "icon3"));
        em.flush();

        assertNotNull(product);
        assertEquals(4, JdbcTestUtils.countRowsInTable(jdbcTemplate, "products"));
    }

}
