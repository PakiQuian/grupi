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
import java.util.Optional;

import static org.junit.Assert.*;

// TODO: rehacer con sql que prearme el entorno
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//// TODO: rehacer con sql que prearme el entorno
//public class RequestJdbcDaoTest {
//
//    private static final int QUANTITY = 10;
//
//    @Autowired
//    private DataSource ds;
//
//    @Autowired
//    private UserJdbcDao userDao;
//
//    @Autowired
//    private RequestJdbcDao requestDao;
//
//    @Autowired
//    private PoolJdbcDao poolDao;
//
//    @Autowired
//    private CompanyJdbcDao companyDao;
//
//    @Autowired
//    private ProductJdbcDao productDao;
//
//    @Autowired
//    private ImageJdbcDao imageDao;
//
//    @Autowired
//    private CategoryJdbcDao categoryDao;
//
//    @Autowired
//    private LocationJdbcDao locationDao;
//
//    private JdbcTemplate jdbcTemplate;
//
//    @Before
//    public void setUp() {
//        jdbcTemplate = new JdbcTemplate(ds);
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "users", "requests", "pools", "products", "companies", "images", "categories", "locations");
//    }
//
//    @Test
//    public void testCreate() {
//        final Company company = companyDao.create("name", "address", "email","phone", 1);
//        final Image image = imageDao.create(new byte[]{1, 2, 3, 4, 5});
//        final Category category = categoryDao.create("Comida", "hamburger");
//        final Location location = locationDao.create("Parque Patricios");
//        final Product product = productDao.create("name", "description", 10, company.getId(), image.getId(), category.getId());
//        final Pool pool = poolDao.create(100, product.getId(), location.getId());
//        final User user = userDao.create("email", "password", "firstName", "lastName", company.getId(), null);
//        final Request request = requestDao.create(QUANTITY, user.getId(), pool.getId());
//
//        assertNotNull(request);
//        assertEquals(QUANTITY, request.getQuantity());
//        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "requests"));
//    }
//
//    @Test
//    public void testFindById() {
//        final Company company = companyDao.create("name", "address", "email","phone", 1);
//        final Image image = imageDao.create(new byte[]{1, 2, 3, 4, 5});
//        final Category category = categoryDao.create("Comida", "hamburger");
//        final Location location = locationDao.create("Parque Patricios");
//        final Product product = productDao.create("name", "description", 10, company.getId(), image.getId(), category.getId());
//        final Pool pool = poolDao.create(100, product.getId(), location.getId());
//        final User user = userDao.create("email", "password", "firstName", "lastName", null, null);
//
//        final Request request = requestDao.create(QUANTITY, user.getId(), pool.getId());
//        final Optional<Request> maybeRequest = requestDao.findById(request.getId());
//
//        assertNotNull(maybeRequest);
//        assertTrue(maybeRequest.isPresent());
//        assertEquals(request.getId(), maybeRequest.get().getId());
//        assertEquals(request.getQuantity(), maybeRequest.get().getQuantity());
//        assertEquals(request.getUserId(), maybeRequest.get().getUserId());
//        assertEquals(request.getPoolId(), maybeRequest.get().getPoolId());
//    }
//
//    @Test
//    public void testFindByIdNotFound() {
//        final Optional<Request> maybeRequest = requestDao.findById(1);
//
//        assertNotNull(maybeRequest);
//        assertFalse(maybeRequest.isPresent());
//    }
//
//    @Test
//    public void testFindByIdNotFoundDifferentId() {
//        final Company company = companyDao.create("name", "address", "email","phone", 1);
//        final Image image = imageDao.create(new byte[]{1, 2, 3, 4, 5});
//        final Category category = categoryDao.create("Comida", "hamburger");
//        final Location location = locationDao.create("Parque Patricios");
//        final Product product = productDao.create("name", "description", 10, company.getId(), image.getId(), category.getId());
//        final Pool pool = poolDao.create(100, product.getId(), location.getId());
//        final User user = userDao.create("email", "password", "firstName", "lastName", company.getId(), null);
//        final Request request = requestDao.create(QUANTITY, user.getId(), pool.getId());
//
//        final Optional<Request> maybeRequest = requestDao.findById(request.getId() + 1);
//
//        assertNotNull(maybeRequest);
//        assertFalse(maybeRequest.isPresent());
//    }
//
//    @Test
//    public void testGetRequests() {
//        final Company company = companyDao.create("name", "address", "email","phone", 1);
//        final Image image = imageDao.create(new byte[]{1, 2, 3, 4, 5});
//        final Category category = categoryDao.create("Comida", "hamburger");
//        final Location location = locationDao.create("Parque Patricios");
//        final Product product = productDao.create("name", "description", 10, company.getId(), image.getId(), category.getId());
//        final Pool pool = poolDao.create(100, product.getId(), location.getId());
//        final User user = userDao.create("email", "password", "firstName", "lastName", company.getId(), null);
//        final Request request = requestDao.create(QUANTITY, user.getId(), pool.getId());
//        final List<Request> foundRequest = requestDao.getRequests(pool.getId());
//
//        assertFalse(foundRequest.isEmpty());
//        assertEquals(1, foundRequest.size());
//        assertEquals(request.getId(), foundRequest.getFirst().getId());
//        assertEquals(request.getQuantity(), foundRequest.getFirst().getQuantity());
//        assertEquals(request.getUserId(), foundRequest.getFirst().getUserId());
//        assertEquals(request.getPoolId(), foundRequest.getFirst().getPoolId());
//    }
//
//    @Test
//    public void testGetRequestsNotFound() {
//        final List<Request> foundRequest = requestDao.getRequests(1);
//
//        assertTrue(foundRequest.isEmpty());
//    }
//
//    @Test
//    public void testGetRequestsNotFoundDifferentId() {
//        final Company company = companyDao.create("name", "address", "email","phone", 1);
//        final Image image = imageDao.create(new byte[]{1, 2, 3, 4, 5});
//        final Category category = categoryDao.create("Comida", "hamburger");
//        final Location location = locationDao.create("Parque Patricios");
//        final Product product = productDao.create("name", "description", 10, company.getId(), image.getId(), category.getId());
//        final Pool pool = poolDao.create(100, product.getId(), location.getId());
//        final User user = userDao.create("email", "password", "firstName", "lastName", company.getId(), null);
//        requestDao.create(QUANTITY, user.getId(), pool.getId());
//        final List<Request> foundRequest = requestDao.getRequests(pool.getId() + 1);
//
//        assertTrue(foundRequest.isEmpty());
//    }
//
//}
