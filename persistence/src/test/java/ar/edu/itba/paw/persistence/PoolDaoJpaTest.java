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
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import java.util.Date;
import java.util.Optional;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
public class PoolDaoJpaTest {

    private static final int NON_EXISTING_POOL_ID = 30;

    @Autowired
    private DataSource ds;

    @Autowired
    private PoolDaoJpa poolDao;

    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager em;

    private Product product;
    private Location location;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        location = new Location(1, "location1");
        User user = new User(1, "email1", "password1", "user1", "user1", location, false, true, "a", null, false, 0, null);
        Company company = new Company(1, "company1", "address1", "companyemail1", "phone1", true, "cbu1", 1, user);
        Category category = new Category(1, "category1", "icon1");
        product = new Product(1, "product1", "description1", 100, 3, company, category);
    }

    @Test
    @Rollback
    public void testCreate() {
        final Pool pool = poolDao.create(50, 10, 150.0, product, location);
        em.flush();

        assertNotNull(pool);
        assertEquals(4, JdbcTestUtils.countRowsInTable(jdbcTemplate, "pools"));
        assertEquals(50, pool.getMinQuantity());
        assertEquals(10, pool.getDownPayment());
        assertEquals(150.0, pool.getPrice(), 0.01);
        assertEquals(Pool.Status.AVAILABLE, pool.getStatus());
        assertNotNull(pool.getCreatedAt());
    }

    @Test
    @Rollback
    public void testEdit() {
        poolDao.edit(1, 200);
        em.flush();

        final Optional<Pool> updatedPool = poolDao.findById(1);

        assertTrue(updatedPool.isPresent());
        assertEquals(200, updatedPool.get().getMinQuantity());
    }

    @Test
    @Rollback
    public void testSetStatus() {
        poolDao.setStatus(1, Pool.Status.DELIVERING);
        em.flush();

        final Optional<Pool> updatedPool = poolDao.findById(1);

        assertTrue(updatedPool.isPresent());
        assertEquals(Pool.Status.DELIVERING, updatedPool.get().getStatus());
    }

    @Test
    @Rollback
    public void testSetStatusPaused() {
        poolDao.setStatus(1, Pool.Status.PAUSED);
        em.flush();

        final Optional<Pool> updatedPool = poolDao.findById(1);

        assertTrue(updatedPool.isPresent());
        assertEquals(Pool.Status.PAUSED, updatedPool.get().getStatus());
    }

    @Test
    @Rollback
    public void testSetStatusCancelled() {
        poolDao.setStatus(1, Pool.Status.CANCELLED);
        em.flush();

        final Optional<Pool> updatedPool = poolDao.findById(1);

        assertTrue(updatedPool.isPresent());
        assertEquals(Pool.Status.CANCELLED, updatedPool.get().getStatus());
    }

    @Test
    @Rollback
    public void testSetStatusFinished() {
        poolDao.setStatus(1, Pool.Status.FINISHED);
        em.flush();

        final Optional<Pool> updatedPool = poolDao.findById(1);

        assertTrue(updatedPool.isPresent());
        assertEquals(Pool.Status.FINISHED, updatedPool.get().getStatus());
    }

    @Test
    @Rollback
    public void testFindById() {
        final Optional<Pool> pool = poolDao.findById(1);

        assertTrue(pool.isPresent());
        assertEquals(1, pool.get().getId());
        assertEquals(100, pool.get().getMinQuantity());
        assertEquals(Pool.Status.AVAILABLE, pool.get().getStatus());
        assertEquals(0, pool.get().getDownPayment());
        assertEquals(100, pool.get().getPrice(), 0.01);
    }

    @Test
    @Rollback
    public void testFindByIdNonExisting() {
        final Optional<Pool> pool = poolDao.findById(NON_EXISTING_POOL_ID);

        assertFalse(pool.isPresent());
    }

    @Test
    @Rollback
    public void testGetAll() {
        final Paginator<Pool> pools = poolDao.getAll(0);

        assertNotNull(pools);
        assertEquals(3, pools.getTotalItems());
        assertEquals(3, pools.getList().size());
    }

    @Test
    @Rollback
    public void testFilter() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("status", "0", QueryCondition.EQUALS, false);

        final Paginator<Pool> pools = poolDao.filter(conditions, 0, "id", false);

        assertEquals(1, pools.getTotalItems());
        assertEquals(1, pools.getList().size());

        final Pool pool = pools.getList().getFirst();
        assertEquals(Pool.Status.AVAILABLE, pool.getStatus());
    }

    @Test
    @Rollback
    public void testFilterByLocation() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("location_id", "1", QueryCondition.EQUALS, false);

        final Paginator<Pool> pools = poolDao.filter(conditions, 0, "id", false);

        assertEquals(3, pools.getTotalItems());
        
        for (Pool pool : pools.getList()) {
            assertEquals(1, pool.getLocation().getId());
        }
    }

    @Test
    @Rollback
    public void testFilterByProduct() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("product_id", "1", QueryCondition.EQUALS, false);

        final Paginator<Pool> pools = poolDao.filter(conditions, 0, "id", false);

        assertEquals(3, pools.getTotalItems());
        
        for (Pool pool : pools.getList()) {
            assertEquals(1, pool.getProduct().getId());
        }
    }

    @Test
    @Rollback
    public void testFilterWithPageSize() {
        final QueryArguments conditions = new QueryArguments();

        final Paginator<Pool> pools = poolDao.filter(conditions, 0, 2, "id", false);

        assertEquals(3, pools.getTotalItems());
        assertEquals(2, pools.getList().size());
    }

    @Test
    @Rollback
    public void testAcceptedOrDeliveredRequestsSum() {
        final Optional<Pool> pool = poolDao.findById(3);

        assertTrue(pool.isPresent());
        // Pool 3 has 2 requests with status FINISHED (3), each with quantity 10
        assertEquals(20, pool.get().getAcceptedOrDeliveredRequestsSum());
    }

    @Test
    @Rollback
    public void testProductsRequestedCount() {
        final Optional<Pool> pool = poolDao.findById(1);

        assertTrue(pool.isPresent());
        // Pool 1 has 2 requests with status PENDING (0), each with quantity 10
        assertEquals(20, pool.get().getProductsRequestedCount());
    }

    @Test
    @Rollback
    public void testPendingRequestsCount() {
        final Optional<Pool> pool = poolDao.findById(1);

        assertTrue(pool.isPresent());
        // Pool 1 has 2 requests with status PENDING (0)
        assertEquals(2, pool.get().getPendingRequestsCount());
    }

    @Test
    @Rollback
    public void testPendingRequestsSum() {
        final Optional<Pool> pool = poolDao.findById(1);

        assertTrue(pool.isPresent());
        // Pool 1 has 2 requests with status PENDING (0), each with quantity 10
        assertEquals(20, pool.get().getPendingRequestsSum());
    }

    @Test
    @Rollback
    public void testAcceptedRequestsCount() {
        final Optional<Pool> pool = poolDao.findById(2);

        assertTrue(pool.isPresent());
        // Pool 2 has 2 requests with status ACCEPTED (1)
        assertEquals(2, pool.get().getAcceptedRequestsCount());
    }

    @Test
    @Rollback
    public void testDeliveredRequestsCount() {
        final Optional<Pool> pool = poolDao.findById(3);

        assertTrue(pool.isPresent());
        // Pool 3 has 2 requests with status FINISHED (3)
        assertEquals(2, pool.get().getDeliveredRequestsCount());
    }

}

