package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.Product;
import ar.edu.itba.paw.models.utils.Paginator;
import ar.edu.itba.paw.models.utils.QueryArguments;
import ar.edu.itba.paw.models.utils.QueryCondition;
import ar.edu.itba.paw.persistence.dao.ProductDaoJpa;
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
import java.util.Optional;

import static org.junit.Assert.*;

// TODO: reimplementar estos tests
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//@Sql(value = "classpath:products.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
//public class ProductJdbcDaoTest {
//
//    private static final String NAME = "name";
//    private static final String DESCRIPTION = "description";
//    private static final double PRICE = 10;
//    private static final int COMPANY_ID = 2;
//    private static final int IMAGE_ID = 2;
//    private static final int CATEGORY_ID = 1;
//
//    private static final int FOUND_ID = 1;
//    private static final String FOUND_NAME = "Coca Cola";
//    private static final String FOUND_DESCRIPTION = "Bebida gaseosa";
//    private static final double FOUND_PRICE = 100;
//    private static final int FOUND_COMPANY_ID = 1;
//    private static final int FOUND_IMAGE_ID = 1;
//    private static final int FOUND_CATEGORY_ID = 1;
//
//    @Autowired
//    private DataSource ds;
//
//    @Autowired
//    private ProductDaoJpa productDao;
//
//    private JdbcTemplate jdbcTemplate;
//
//    @Before
//    public void setUp() {
//        jdbcTemplate = new JdbcTemplate(ds);
//    }
//
//    @Test
//    public void testCreate() {
//        final Product product = productDao.create(NAME, DESCRIPTION, PRICE, COMPANY_ID, IMAGE_ID, CATEGORY_ID);
//
//        assertNotNull(product);
//        assertEquals(NAME, product.getName());
//        assertEquals(DESCRIPTION, product.getDescription());
//        assertEquals(PRICE, product.getPrice(), 0);
//        assertEquals(COMPANY_ID, product.getCompanyId());
//        assertEquals(IMAGE_ID, product.getImageId());
//        assertEquals(CATEGORY_ID, product.getCategoryId());
//        assertEquals(2, JdbcTestUtils.countRowsInTable(jdbcTemplate, "products"));
//    }
//
//    @Test
//    public void testGetAll() {
//        final Paginator<Product> foundProduct = productDao.getAll(-1);
//
//        assertNotNull(foundProduct);
//        assertEquals(1, foundProduct.getList().size());
//        assertEquals(FOUND_ID, foundProduct.getList().getFirst().getId());
//        assertEquals(FOUND_NAME, foundProduct.getList().getFirst().getName());
//        assertEquals(FOUND_DESCRIPTION, foundProduct.getList().getFirst().getDescription());
//        assertEquals(FOUND_PRICE, foundProduct.getList().getFirst().getPrice(), 0);
//        assertEquals(FOUND_COMPANY_ID, foundProduct.getList().getFirst().getCompanyId());
//        assertEquals(FOUND_IMAGE_ID, foundProduct.getList().getFirst().getImageId());
//        assertEquals(FOUND_CATEGORY_ID, foundProduct.getList().getFirst().getCategoryId());
//    }
//
//    @Test
//    public void testGetAllEmpty() {
//        final Paginator<Product> foundProduct = productDao.getAll(2);
//
//        assertTrue(foundProduct.getList().isEmpty());
//    }
//
//    @Test
//    public void testFilterByName() {
//        QueryArguments conditions = new QueryArguments();
//        conditions.put("p.name", FOUND_NAME, QueryCondition.ILIKE, false);
//
//        final Paginator<Product> foundProduct = productDao.filter(conditions, -1);
//
//        assertNotNull(foundProduct);
//        assertEquals(1, foundProduct.getList().size());
//        assertEquals(FOUND_ID, foundProduct.getList().getFirst().getId());
//    }
//
//    @Test
//    public void testFilterByNameEmpty() {
//        QueryArguments conditions = new QueryArguments();
//        conditions.put("p.name", NAME, QueryCondition.ILIKE, false);
//
//        final Paginator<Product> foundProduct = productDao.filter(conditions, -1);
//
//        assertTrue(foundProduct.getList().isEmpty());
//    }
//
//    @Test
//    public void testFindById() {
//        final Optional<Product> foundProduct = productDao.findById(FOUND_ID);
//
//        assertNotNull(foundProduct);
//        assertTrue(foundProduct.isPresent());
//        assertEquals(FOUND_ID, foundProduct.get().getId());
//    }
//
//    @Test
//    public void testFindByIdNotFound() {
//        final Optional<Product> foundProduct = productDao.findById(100);
//
//        assertNotNull(foundProduct);
//        assertFalse(foundProduct.isPresent());
//    }
//
//}
