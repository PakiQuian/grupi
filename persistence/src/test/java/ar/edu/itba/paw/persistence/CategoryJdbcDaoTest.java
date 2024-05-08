package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Category;
import ar.edu.itba.paw.models.Company;
import ar.edu.itba.paw.persistence.dao.CategoryJdbcDao;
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
public class CategoryJdbcDaoTest {

    private static final String NAME = "name";
    private static final String ICON_NAME = "iconName";

    @Autowired
    private DataSource ds;

    @Autowired
    private CategoryJdbcDao categoryDao;

    private JdbcTemplate jdbcTemplate;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "categories");
    }

    @Test
    public void testCreate() {
        final Category category = categoryDao.create(NAME, ICON_NAME);

        assertNotNull(category);
        assertEquals(NAME, category.getName());
        assertEquals(ICON_NAME, category.getIconName());
        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "categories"));
    }

    @Test
    public void testFindById() {
        final Category category = categoryDao.create(NAME, ICON_NAME);
        final Category foundCategory = categoryDao.findById(category.getId()).orElse(null);

        assertNotNull(foundCategory);
        assertEquals(category.getId(), foundCategory.getId());
        assertEquals(category.getName(), foundCategory.getName());
        assertEquals(category.getIconName(), foundCategory.getIconName());
    }

    @Test
    public void testFindByIdNotFound() {
        final Category foundCategory = categoryDao.findById(1).orElse(null);

        assertNull(foundCategory);
    }

    @Test
    public void testFindByIdDifferentId() {
        final Category category = categoryDao.create(NAME, ICON_NAME);
        final Category foundCategory = categoryDao.findById(category.getId() + 1).orElse(null);

        assertNull(foundCategory);
    }

    @Test
    public void testGetAll() {
        final Category cat = categoryDao.create(NAME, ICON_NAME);
        final Category cat2 = categoryDao.create(NAME + "2", ICON_NAME);

        final List<Category> categories = categoryDao.getAll();

        assertEquals(2, categoryDao.getAll().size());
        assertEquals(categories.getFirst(), cat);
        assertEquals(categories.getLast(), cat2);
    }

    @Test
    public void testGetAllEmpty() {
        final List<Category> categories = categoryDao.getAll();

        assertTrue(categories.isEmpty());
    }
}
