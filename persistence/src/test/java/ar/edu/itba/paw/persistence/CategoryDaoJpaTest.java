package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.Category;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.persistence.config.TestConfig;
import ar.edu.itba.paw.persistence.dao.CategoryDaoJpa;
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
public class CategoryDaoJpaTest {

    private static final int NON_EXISTING_CATEGORY_ID = 30;

    @Autowired
    private DataSource ds;

    @Autowired
    private CategoryDaoJpa categoryDao;

    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager em;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    @Test
    @Rollback
    public void testCreate() {
        final Category category = categoryDao.create("category4", "icon4");
        em.flush();

        assertNotNull(category);
        assertEquals(4, JdbcTestUtils.countRowsInTable(jdbcTemplate, "categories"));
        assertEquals("category4", category.getName());
        assertEquals("icon4", category.getIconName());
    }

    @Test
    @Rollback
    public void testFindById() {
        final Optional<Category> category = categoryDao.findById(1);

        assertTrue(category.isPresent());
        assertEquals(1, category.get().getId());
        assertEquals("category1", category.get().getName());
        assertEquals("icon1", category.get().getIconName());
    }

    @Test
    @Rollback
    public void testFindByIdNonExisting() {
        final Optional<Category> category = categoryDao.findById(NON_EXISTING_CATEGORY_ID);

        assertFalse(category.isPresent());
    }

    @Test
    @Rollback
    public void testGetAll() {
        final List<Category> categories = categoryDao.getAll();

        assertNotNull(categories);
        assertEquals(3, categories.size());
    }

    @Test
    @Rollback
    public void testFilter() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("name", "category1", QueryCondition.ILIKE, false);

        final List<Category> categories = categoryDao.filter(conditions);

        assertEquals(1, categories.size());

        final Category category = categories.getFirst();

        assertEquals(1, category.getId());
        assertEquals("category1", category.getName());
        assertEquals("icon1", category.getIconName());
    }

    @Test
    @Rollback
    public void testFilterByIconName() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("icon_name", "icon2", QueryCondition.ILIKE, false);

        final List<Category> categories = categoryDao.filter(conditions);

        assertEquals(1, categories.size());
        
        final Category category = categories.getFirst();
        assertEquals("icon2", category.getIconName());
    }

    @Test
    @Rollback
    public void testFilterMultipleResults() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("name", "category", QueryCondition.ILIKE, false);

        final List<Category> categories = categoryDao.filter(conditions);

        // Should match all categories that contain "category"
        assertEquals(3, categories.size());
    }

    @Test
    @Rollback
    public void testFilterNoResults() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("name", "nonexistent", QueryCondition.ILIKE, false);

        final List<Category> categories = categoryDao.filter(conditions);

        assertEquals(0, categories.size());
    }

    @Test
    @Rollback
    public void testCreateWithSpecialCharacters() {
        final Category category = categoryDao.create("Category & Special", "icon-special");
        em.flush();

        assertNotNull(category);
        assertEquals("Category & Special", category.getName());
        assertEquals("icon-special", category.getIconName());
    }

}

