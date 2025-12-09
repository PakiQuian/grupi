package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.*;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.persistence.config.TestConfig;
import ar.edu.itba.paw.persistence.dao.ProductDaoJpa;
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

import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
public class ProductDaoJpaTest {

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
    private Category category;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        Location location = new Location(1, "location1");
        user = new User(1, "email1", "password1", "user1", "user1", location, false, true, "a", null, false, 0, null);
        company = new Company(1, "company1", "address1", "companyemail1", "phone1", true, "cbu1", 1, user);
        category = new Category(1, "category1", "icon1");
    }

    @Test
    @Rollback
    public void testCreate() {
        final Product product = productDao.create("product4", "description4", 400, 4, company, category);
        em.flush();

        assertNotNull(product);
        assertEquals(4, JdbcTestUtils.countRowsInTable(jdbcTemplate, "products"));
        assertEquals("product4", product.getName());
        assertEquals("description4", product.getDescription());
        assertEquals(400, product.getPrice(), 0.01);
        assertEquals(4, product.getDocumentId());
        assertTrue(product.isActive());
    }

    @Test
    @Rollback
    public void testEdit() {
        productDao.edit(1, "product_edited", "description_edited", 500, 2, new Category(2, "category2", "icon2"));
        em.flush();

        final Optional<Product> updatedProduct = productDao.findById(1);

        assertTrue(updatedProduct.isPresent());
        assertEquals("product_edited", updatedProduct.get().getName());
        assertEquals("description_edited", updatedProduct.get().getDescription());
        assertEquals(500, updatedProduct.get().getPrice(), 0.01);
        assertEquals(2, updatedProduct.get().getDocumentId());
        assertEquals(2, updatedProduct.get().getCategory().getId());
    }

    @Test
    @Rollback
    public void testDelete() {
        productDao.delete(1);
        em.flush();

        final Optional<Product> deletedProduct = productDao.findById(1);

        assertTrue(deletedProduct.isPresent());
        assertFalse(deletedProduct.get().isActive());
    }

    @Test
    @Rollback
    public void testFindById() {
        final Optional<Product> product = productDao.findById(1);

        assertTrue(product.isPresent());
        assertEquals(1, product.get().getId());
        assertEquals("product1", product.get().getName());
        assertEquals("description1", product.get().getDescription());
        assertEquals(100, product.get().getPrice(), 0.01);
        assertEquals(3, product.get().getDocumentId());
        assertEquals(1, product.get().getCompany().getId());
        assertEquals(1, product.get().getCategory().getId());
        assertTrue(product.get().isActive());
    }

    @Test
    @Rollback
    public void testFindByIdNonExisting() {
        final Optional<Product> product = productDao.findById(NON_EXISTING_PRODUCT_ID);
        assertFalse(product.isPresent());
    }

    @Test
    @Rollback
    public void testGetAllFromCompany() {
        final List<Product> products = productDao.getAllFromCompany(1);
        
        assertNotNull(products);
        assertEquals(3, products.size());
        
        for (Product product : products) {
            assertEquals(1, product.getCompany().getId());
        }
    }

    @Test
    @Rollback
    public void testGetAllFromRequest() {
        final List<Product> products = productDao.getAllFromRequest(3);
        
        assertNotNull(products);
        assertTrue(products.size() > 0);
    }

    @Test
    @Rollback
    public void testFilter() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("name", "product1", QueryCondition.ILIKE, false);
        final Paginator<Product> paginator = productDao.filter(conditions, 0, "name", false);

        assertEquals(1, paginator.getTotalItems());
        assertEquals(1, paginator.getList().size());

        final Product product = paginator.getList().getFirst();

        assertEquals(1, product.getId());
        assertEquals("product1", product.getName());
        assertEquals("description1", product.getDescription());
        assertEquals(100, product.getPrice(), 0.01);
        assertEquals(3, product.getDocumentId());
        assertEquals(1, product.getCompany().getId());
        assertEquals(1, product.getCategory().getId());
    }

    @Test
    @Rollback
    public void testFilterByActive() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("active", "true", QueryCondition.EQUALS, false);
        final Paginator<Product> paginator = productDao.filter(conditions, 0, "name", false);

        assertEquals(2, paginator.getTotalItems());
        assertEquals(2, paginator.getList().size());

        for (Product product : paginator.getList()) {
            assertTrue(product.isActive());
        }
    }

    @Test
    @Rollback
    public void testFilterByCategory() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("category_id", "1", QueryCondition.EQUALS, false);
        final Paginator<Product> paginator = productDao.filter(conditions, 0, "name", false);

        assertEquals(1, paginator.getTotalItems());
        
        final Product product = paginator.getList().getFirst();
        assertEquals(1, product.getCategory().getId());
    }

    @Test
    @Rollback
    public void testFilterByCompany() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("company_id", "1", QueryCondition.EQUALS, false);
        final Paginator<Product> paginator = productDao.filter(conditions, 0, "name", false);

        assertEquals(3, paginator.getTotalItems());
        
        for (Product product : paginator.getList()) {
            assertEquals(1, product.getCompany().getId());
        }
    }

    @Test
    @Rollback
    public void testProductRatingFormula() {
        final Optional<Product> product = productDao.findById(3);

        assertTrue(product.isPresent());
        // Product 3 has 2 reviews with ratings 5 and 4, so average should be 4.5
        assertEquals(4.5, product.get().getRating(), 0.1);
    }

}

