package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Company;
import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.models.Product;
import ar.edu.itba.paw.persistence.dao.CategoryJdbcDao;
import ar.edu.itba.paw.persistence.dao.CompanyJdbcDao;
import ar.edu.itba.paw.persistence.dao.ImageJdbcDao;
import ar.edu.itba.paw.persistence.dao.ProductJdbcDao;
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

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
public class ProductJdbcDaoTest {

    private static final String NAME = "name";
    private static final String DESCRIPTION = "description";
    private static final double PRICE = 10;
    private static final int IMAGE = 1;
    @Autowired
    private DataSource ds;

    @Autowired
    private CompanyJdbcDao companyDao;

    @Autowired
    private ProductJdbcDao productDao;

    @Autowired
    private ImageJdbcDao imageDao;

    @Autowired
    private CategoryJdbcDao categoryDao;

    private JdbcTemplate jdbcTemplate;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "products", "companies", "images", "categories");
    }

    @Test
    public void testCreate() {
        final Company company = companyDao.create("name", "address", "email", "phone", IMAGE);
        final Image image = imageDao.create(new byte[]{1, 2, 3, 4, 5});
        final Category category = categoryDao.create("Comida", "hamburger");
        final Product product = productDao.create(NAME, DESCRIPTION, PRICE, company.getId(), image.getId(), category.getId());

        assertNotNull(product);
        assertEquals(NAME, product.getName());
        assertEquals(DESCRIPTION, product.getDescription());
        assertEquals(PRICE, product.getPrice(), 0);
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "products"));
    }

    @Test
    public void testFindProducts() {
        final Company company = companyDao.create("name", "address", "email", "phone", IMAGE);
        final Image image = imageDao.create(new byte[]{1, 2, 3, 4, 5});
        final Category category = categoryDao.create("Comida", "hamburger");
        final Product product = productDao.create(NAME, DESCRIPTION, PRICE, company.getId(), image.getId(), category.getId());
        final List<Product> foundProduct = productDao.findProducts();

        assertNotNull(foundProduct);
        assertEquals(1, foundProduct.size());
        assertEquals(product.getId(), foundProduct.getFirst().getId());
    }

    @Test
    public void testFindProductsEmpty() {
        final List<Product> foundProduct = productDao.findProducts();

        assertNull(foundProduct);
    }

    @Test
    public void testFindProductsByName() {
        final Company company = companyDao.create("name", "address", "email", "phone", IMAGE);
        final Image image = imageDao.create(new byte[]{1, 2, 3, 4, 5});
        final Category category = categoryDao.create("Comida", "hamburger");
        final Product product = productDao.create(NAME, DESCRIPTION, PRICE, company.getId(), image.getId(), category.getId());
        final List<Product> foundProduct = productDao.findProducts(NAME);

        assertNotNull(foundProduct);
        assertEquals(1, foundProduct.size());
        assertEquals(product.getId(), foundProduct.getFirst().getId());
    }

    @Test
    public void testFindProductsByNameEmpty() {
        final List<Product> foundProduct = productDao.findProducts(NAME);

        assertNull(foundProduct);
    }

    @Test
    public void testFindProductsByNameDifferentName() {
        final Company company = companyDao.create("name", "address", "email", "phone", IMAGE);
        final Image image = imageDao.create(new byte[]{1, 2, 3, 4, 5});
        final Category category = categoryDao.create("Comida", "hamburger");
        productDao.create(NAME, DESCRIPTION, PRICE, company.getId(), image.getId(), category.getId());
        final List<Product> foundProduct = productDao.findProducts("AAA");

        assertNull(foundProduct);
    }

    @Test
    public void testFindProductsByCategory() {
        final Company company = companyDao.create("name", "address", "email", "phone", IMAGE);
        final Image image = imageDao.create(new byte[]{1, 2, 3, 4, 5});
        final Category category = categoryDao.create("Comida", "hamburger");
        final Product product = productDao.create(NAME, DESCRIPTION, PRICE, company.getId(), image.getId(), category.getId());
        final List<Product> foundProduct = productDao.findProductsByCat(category.getId());

        assertNotNull(foundProduct);
        assertEquals(1, foundProduct.size());
        assertEquals(product.getId(), foundProduct.getFirst().getId());
    }

    @Test
    public void testFindProductsByCategoryEmpty() {
        final List<Product> foundProduct = productDao.findProductsByCat(1);

        assertNull(foundProduct);
    }

    @Test
    public void testFindProductsByCategoryDifferentCategory() {
        final Company company = companyDao.create("name", "address", "email", "phone", IMAGE);
        final Image image = imageDao.create(new byte[]{1, 2, 3, 4, 5});
        final Category category = categoryDao.create("Comida", "hamburger");
        productDao.create(NAME, DESCRIPTION, PRICE, company.getId(), image.getId(), category.getId());
        final List<Product> foundProduct = productDao.findProductsByCat(category.getId() + 1);

        assertNull(foundProduct);
    }

    @Test
    public void testFindById() {
        final Company company = companyDao.create("name", "address", "email", "phone", IMAGE);
        final Image image = imageDao.create(new byte[]{1, 2, 3, 4, 5});
        final Category category = categoryDao.create("Comida", "hamburger");
        final Product product = productDao.create(NAME, DESCRIPTION, PRICE, company.getId(), image.getId(), category.getId());
        final Optional<Product> foundProduct = productDao.findById(product.getId());

        assertNotNull(foundProduct);
        assertTrue(foundProduct.isPresent());
        assertEquals(product.getId(), foundProduct.get().getId());
    }

    @Test
    public void testFindByIdNotFound() {
        final Optional<Product> foundProduct = productDao.findById(1);

        assertNotNull(foundProduct);
        assertFalse(foundProduct.isPresent());
    }

    @Test
    public void testFindByIdNotFoundDifferentId() {
        final Company company = companyDao.create("name", "address", "email", "phone", IMAGE);
        final Image image = imageDao.create(new byte[]{1, 2, 3, 4, 5});
        final Category category = categoryDao.create("Comida", "hamburger");
        final Product product = productDao.create(NAME, DESCRIPTION, PRICE, company.getId(), image.getId(), category.getId());
        final Optional<Product> foundProduct = productDao.findById(product.getId() + 1);

        assertNotNull(foundProduct);
        assertFalse(foundProduct.isPresent());
    }
}
