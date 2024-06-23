package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.persistence.config.TestConfig;
import ar.edu.itba.paw.persistence.dao.PoolDaoJpa;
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

import java.util.List;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
public class PoolJdbcDaoTest {

    private static final int NON_EXISTING_POOL_ID = 30;

    @Autowired
    private DataSource ds;

    @Autowired
    private PoolDaoJpa poolDao;

    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager em;

    private User user;
    private Company company;
    private Product product;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        user = new User(3, "email3", "password3", "user3", "user3", new Location(3, "location3"), true, "c", false, 0, null);
        company = new Company(1, "company1", "address1", "companyemail1", "phone1", true,"cbu1", 1, user);
        product = new Product(3, "product3", "description3", 300, 1, company, new Category(3, "category3", "icon3"));
    }

    @Test
    @Rollback
    public void testCreate() {
        final Pool pool = poolDao.create(1, 1, 1, product, new Location(1, "location1"));
        em.flush();

        assertNotNull(pool);
        assertEquals(4, JdbcTestUtils.countRowsInTable(jdbcTemplate, "pools"));
    }

    @Test
    @Rollback
    public void testEdit() {
        poolDao.edit(1, 1);
        em.flush();

        final Pool pool = poolDao.findById(1).orElseThrow();
        assertEquals(1, pool.getMinQuantity());
    }

    @Test
    @Rollback
    public void testSetStatus() {
        poolDao.setStatus(1, Pool.Status.FINISHED);
        em.flush();

        final Pool pool = poolDao.findById(1).orElseThrow();
        assertEquals(Pool.Status.FINISHED, pool.getStatus());
    }

    @Test
    @Rollback
    public void testFindById() {
        final Pool pool = poolDao.findById(1).orElseThrow();

        assertEquals(1, pool.getId());
        assertEquals(100, pool.getMinQuantity());
        assertEquals(Pool.Status.AVAILABLE, pool.getStatus());
        assertEquals(0, pool.getDownPayment());
        assertEquals(100, pool.getPrice(), 0);
        assertEquals(1, pool.getProduct().getId());
        assertEquals(1, pool.getLocation().getId());
    }

    @Test
    @Rollback
    public void testFindByIdNonExisting() {
        assertFalse(poolDao.findById(NON_EXISTING_POOL_ID).isPresent());
    }

    @Test
    @Rollback
    public void testGetAll() {
        final List<Pool> pools = poolDao.getAll(0).getList();
        assertEquals(3, pools.size());
    }

    @Test
    @Rollback
    public void testFilter() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("p.min_quantity", 100, QueryCondition.EQUALS, false);

        final Paginator<Pool> paginator = poolDao.filter(conditions, 0, "id", true);

        assertEquals(3, paginator.getList().size());
    }

}
