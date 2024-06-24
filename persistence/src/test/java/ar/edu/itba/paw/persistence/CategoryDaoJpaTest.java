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
    public void testFindById() {
        final Optional<Category> category = categoryDao.findById(1);
        em.flush();

        assertTrue(category.isPresent());
        assertEquals(1, category.get().getId());
        assertEquals("category1", category.get().getName());
        assertEquals("icon1", category.get().getIconName());
    }

    @Test
    @Rollback
    public void testFindByIdNonExisting() {
        final Optional<Category> category = categoryDao.findById(NON_EXISTING_CATEGORY_ID);
        em.flush();

        assertFalse(category.isPresent());
    }

    @Test
    @Rollback
    public void testGetAll() {
        final List<Category> categories = categoryDao.getAll();
        em.flush();

        assertEquals(3, categories.size());
        assertEquals(3, categories.getFirst().getId());
        assertEquals("category3", categories.getFirst().getName());
        assertEquals("icon3", categories.getFirst().getIconName());
        assertEquals(2, categories.get(1).getId());
        assertEquals("category2", categories.get(1).getName());
        assertEquals("icon2", categories.get(1).getIconName());
        assertEquals(1, categories.get(2).getId());
        assertEquals("category1", categories.get(2).getName());
        assertEquals("icon1", categories.get(2).getIconName());
    }

    @Test
    @Rollback
    public void testEmptyFilter() {
        final List<Category> categories = categoryDao.filter(null);
        em.flush();

        assertEquals(3, categories.size());
        assertEquals(3, categories.getFirst().getId());
        assertEquals("category3", categories.getFirst().getName());
        assertEquals("icon3", categories.getFirst().getIconName());
        assertEquals(2, categories.get(1).getId());
        assertEquals("category2", categories.get(1).getName());
        assertEquals("icon2", categories.get(1).getIconName());
        assertEquals(1, categories.get(2).getId());
        assertEquals("category1", categories.get(2).getName());
        assertEquals("icon1", categories.get(2).getIconName());
    }

    @Test
    @Rollback
    public void testFilter() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("name", "category1", QueryCondition.ILIKE, false);
        final List<Category> categories = categoryDao.filter(conditions);
        em.flush();

        assertEquals(1, categories.size());
        assertEquals(1, categories.getFirst().getId());
        assertEquals("category1", categories.getFirst().getName());
        assertEquals("icon1", categories.getFirst().getIconName());
    }

    @Test
    @Rollback
    public void testFilterNonExisting() {
        QueryArguments conditions = new QueryArguments();
        conditions.put("name", "category4", QueryCondition.ILIKE, false);
        final List<Category> categories = categoryDao.filter(conditions);
        em.flush();

        assertTrue(categories.isEmpty());
    }

    @Test
    @Rollback
    public void testFilterMultipleConditions() {
        QueryArguments conditions = new QueryArguments();
        conditions.put("name", "category1", QueryCondition.ILIKE, false);
        conditions.put("iconName", "icon1", QueryCondition.ILIKE, false);
        final List<Category> categories = categoryDao.filter(conditions);
        em.flush();

        assertEquals(1, categories.size());
        assertEquals(1, categories.getFirst().getId());
        assertEquals("category1", categories.getFirst().getName());
        assertEquals("icon1", categories.getFirst().getIconName());
    }

    @Test
    @Rollback
    public void testFilterMultipleConditionsNonExisting() {
        QueryArguments conditions = new QueryArguments();
        conditions.put("name", "category1", QueryCondition.ILIKE, false);
        conditions.put("iconName", "icon2", QueryCondition.ILIKE, false);
        final List<Category> categories = categoryDao.filter(conditions);
        em.flush();

        assertTrue(categories.isEmpty());
    }

    @Test
    @Rollback
    public void testFilterMultipleResponse() {
        QueryArguments conditions = new QueryArguments();
        conditions.put("name", "category1", QueryCondition.ILIKE, true);
        conditions.put("icon_name", "icon2", QueryCondition.ILIKE, false);
        final List<Category> categories = categoryDao.filter(conditions);
        em.flush();

        assertEquals(2, categories.size());
        assertEquals(2, categories.getFirst().getId());
        assertEquals("category2", categories.getFirst().getName());
        assertEquals("icon2", categories.getFirst().getIconName());
        assertEquals(1, categories.get(1).getId());
        assertEquals("category1", categories.get(1).getName());
        assertEquals("icon1", categories.get(1).getIconName());
    }

}
