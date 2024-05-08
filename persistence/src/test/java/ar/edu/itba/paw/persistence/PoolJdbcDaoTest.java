package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.*;
import ar.edu.itba.paw.persistence.dao.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;

import javax.sql.DataSource;

import java.util.List;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
public class PoolJdbcDaoTest {

    private static final int MIN_QUANTITY = 10;
    private static final int IMAGE = 1;
    @Autowired
    private DataSource ds;

    @Autowired
    private PoolJdbcDao poolDao;

    @Autowired
    private CompanyJdbcDao companyDao;

    @Autowired
    private ProductJdbcDao productDao;

    @Autowired
    private ImageJdbcDao imageDao;

    @Autowired
    private CategoryJdbcDao categoryDao;

    @Autowired
    private LocationJdbcDao locationDao;

    private JdbcTemplate jdbcTemplate;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "pools", "products", "companies", "images", "categories", "locations");
    }

    @Test
    public void testCreate() {
        final Company company = companyDao.create("name", "address", "email", "phone", IMAGE);
        final Image image = imageDao.create(new byte[]{1, 2, 3, 4, 5});
        final Category category = categoryDao.create("Comida", "hamburger");
        final Location location = locationDao.create("Parque Patricios");
        final Product product = productDao.create("name", "description", 10, company.getId(), image.getId(), category.getId());
        final Pool pool = poolDao.create(MIN_QUANTITY, product.getId(), location.getId());

        assertNotNull(pool);
        assertEquals(MIN_QUANTITY, pool.getMinQuantity());
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "pools"));
    }

    @Test
    public void testFindById() {
        final Company company = companyDao.create("name", "address", "email", "phone", IMAGE);
        final Image image = imageDao.create(new byte[]{1, 2, 3, 4, 5});
        final Category category = categoryDao.create("Comida", "hamburger");
        final Location location = locationDao.create("Parque Patricios");
        final Product product = productDao.create("name", "description", 10, company.getId(), image.getId(), category.getId());
        final Pool pool = poolDao.create(MIN_QUANTITY, product.getId(), location.getId());
        final Pool foundPool = poolDao.findById(pool.getId()).orElse(null);

        assertNotNull(foundPool);
        assertEquals(pool.getId(), foundPool.getId());
        assertEquals(pool.getMinQuantity(), foundPool.getMinQuantity());
        assertEquals(pool.getProductId(), foundPool.getProductId());
        assertEquals(pool.getLocationId(), foundPool.getLocationId());
    }

    @Test
    public void testFindByIdNotFound() {
        final Pool foundPool = poolDao.findById(1).orElse(null);

        assertNull(foundPool);
    }

    @Test
    public void testFindByIdNotFoundDifferentId() {
        final Company company = companyDao.create("name", "address", "email", "phone", IMAGE);
        final Image image = imageDao.create(new byte[]{1, 2, 3, 4, 5});
        final Category category = categoryDao.create("Comida", "hamburger");
        final Location location = locationDao.create("Parque Patricios");
        final Product product = productDao.create("name", "description", 10, company.getId(), image.getId(), category.getId());
        final Pool pool = poolDao.create(MIN_QUANTITY, product.getId(), location.getId());
        final Pool foundPool = poolDao.findById(pool.getId() + 1).orElse(null);

        assertNull(foundPool);
    }

    @Test
    public void testGetPools() {
        final Company company = companyDao.create("name", "address", "email", "phone", IMAGE);
        final Image image = imageDao.create(new byte[]{1, 2, 3, 4, 5});
        final Category category = categoryDao.create("Comida", "hamburger");
        final Location location = locationDao.create("Parque Patricios");
        final Product product = productDao.create("name", "description", 10, company.getId(), image.getId(), category.getId());
        final Pool pool = poolDao.create(MIN_QUANTITY, product.getId(), location.getId());
        final List<Pool> foundPool = poolDao.getPools();

        assertNotNull(foundPool);
        assertEquals(1, foundPool.size());
        assertEquals(pool.getId(), foundPool.getFirst().getId());
        assertEquals(pool.getMinQuantity(), foundPool.getFirst().getMinQuantity());
        assertEquals(pool.getProductId(), foundPool.getFirst().getProductId());
        assertEquals(pool.getLocationId(), foundPool.getFirst().getLocationId());
    }

    @Test
    public void testGetPoolsEmpty() {
        final List<Pool> foundPool = poolDao.getPools();

        assertNull(foundPool);
    }

    @Test
    public void testGetPoolsByProductId() {
        final Company company = companyDao.create("name", "address", "email", "phone", IMAGE);
        final Image image = imageDao.create(new byte[]{1, 2, 3, 4, 5});
        final Category category = categoryDao.create("Comida", "hamburger");
        final Location location = locationDao.create("Parque Patricios");
        final Product product = productDao.create("name", "description", 10, company.getId(), image.getId(), category.getId());
        final Pool pool = poolDao.create(MIN_QUANTITY, product.getId(), location.getId());
        final List<Pool> foundPool = poolDao.getPools(product.getId());

        assertNotNull(foundPool);
        assertEquals(1, foundPool.size());
        assertEquals(pool.getId(), foundPool.getFirst().getId());
        assertEquals(pool.getMinQuantity(), foundPool.getFirst().getMinQuantity());
        assertEquals(pool.getProductId(), foundPool.getFirst().getProductId());
        assertEquals(pool.getLocationId(), foundPool.getFirst().getLocationId());
    }

    @Test
    public void testGetPoolsByProductIdEmpty() {
        final List<Pool> foundPool = poolDao.getPools(1);

        assertNull(foundPool);
    }

    @Test
    public void testGetPoolsByProductIdDifferentId() {
        final Company company = companyDao.create("name", "address", "email", "phone", IMAGE);
        final Image image = imageDao.create(new byte[]{1, 2, 3, 4, 5});
        final Category category = categoryDao.create("Comida", "hamburger");
        final Location location = locationDao.create("Parque Patricios");
        final Product product = productDao.create("name", "description", 10, company.getId(), image.getId(), category.getId());
        poolDao.create(MIN_QUANTITY, product.getId(), location.getId());
        final List<Pool> foundPool = poolDao.getPools(product.getId() + 1);

        assertNull(foundPool);
    }

}
