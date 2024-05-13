package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.persistence.dao.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Sql(value = "classpath:pools.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public class PoolJdbcDaoTest {

    private static final int ID = 2;
    private static final int MIN_QUANTITY = 10;
    private static final int PRODUCT_ID = 2;
    private static final int LOCATION_ID = 1;

    private static final int FOUND_ID = 1;
    private static final int FOUND_MIN_QUANTITY = 10;
    private static final int FOUND_PRODUCT_ID = 1;
    private static final int FOUND_LOCATION_ID = 1;
    private static final boolean FOUND_FINISHED = false;
    private static final boolean FOUND_CANCELED = false;

    @Autowired
    private DataSource ds;

    @Autowired
    private PoolJdbcDao poolDao;

    private JdbcTemplate jdbcTemplate;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    @Test
    public void testCreate() {
        final Pool pool = poolDao.create(MIN_QUANTITY, PRODUCT_ID, LOCATION_ID);

        assertNotNull(pool);
        assertEquals(ID, pool.getId());
        assertEquals(MIN_QUANTITY, pool.getMinQuantity());
        assertEquals(2, JdbcTestUtils.countRowsInTable(jdbcTemplate, "pools"));
    }

    @Test
    public void testFindById() {
        final Pool foundPool = poolDao.findById(FOUND_ID).orElse(null);

        assertNotNull(foundPool);
        assertEquals(FOUND_ID, foundPool.getId());
        assertEquals(FOUND_MIN_QUANTITY, foundPool.getMinQuantity());
        assertEquals(FOUND_PRODUCT_ID, foundPool.getProductId());
        assertEquals(FOUND_LOCATION_ID, foundPool.getLocationId());
        assertEquals(FOUND_FINISHED, foundPool.isFinished());
        assertEquals(FOUND_CANCELED, foundPool.isCanceled());
    }

    @Test
    public void testFindByIdNotFound() {
        final Pool foundPool = poolDao.findById(100).orElse(null);

        assertNull(foundPool);
    }

    @Test
    public void testGetAll() {
        final Paginator<Pool> foundPool = poolDao.getAll(-1);

        assertNotNull(foundPool);
        assertEquals(1, foundPool.getList().size());
        assertEquals(FOUND_ID, foundPool.getList().getFirst().getId());
        assertEquals(FOUND_MIN_QUANTITY, foundPool.getList().getFirst().getMinQuantity());
        assertEquals(FOUND_PRODUCT_ID, foundPool.getList().getFirst().getProductId());
        assertEquals(FOUND_LOCATION_ID, foundPool.getList().getFirst().getLocationId());
        assertEquals(FOUND_FINISHED, foundPool.getList().getFirst().isFinished());
        assertEquals(FOUND_CANCELED, foundPool.getList().getFirst().isCanceled());
    }

    @Test
    public void testGetAllEmpty() {
        final Paginator<Pool> foundPool = poolDao.getAll(2);

        assertTrue(foundPool.getList().isEmpty());
    }

    @Test
    public void testGetAllByProductId() {
        final HashMap<String, Object> conditions = new HashMap<>();
        conditions.put("product_id", FOUND_PRODUCT_ID);

        final Paginator<Pool> foundPool = poolDao.filter(conditions, -1);

        assertNotNull(foundPool);
        assertEquals(1, foundPool.getList().size());
        assertEquals(FOUND_ID, foundPool.getList().getFirst().getId());
        assertEquals(FOUND_MIN_QUANTITY, foundPool.getList().getFirst().getMinQuantity());
        assertEquals(FOUND_PRODUCT_ID, foundPool.getList().getFirst().getProductId());
        assertEquals(FOUND_LOCATION_ID, foundPool.getList().getFirst().getLocationId());
        assertEquals(FOUND_FINISHED, foundPool.getList().getFirst().isFinished());
        assertEquals(FOUND_CANCELED, foundPool.getList().getFirst().isCanceled());
    }

    @Test
    public void testGetAllByProductIdEmpty() {
        final HashMap<String, Object> conditions = new HashMap<>();
        conditions.put("product_id", PRODUCT_ID);

        final Paginator<Pool> foundPool = poolDao.filter(conditions, -1);

        assertTrue(foundPool.getList().isEmpty());
    }

}
