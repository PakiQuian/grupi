package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.Category;
import ar.edu.itba.paw.persistence.dao.CategoryDaoJpa;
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
import java.util.List;

import static org.junit.Assert.*;

// TODO: reimplementar estos tests
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//@Sql(value = "classpath:categories.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
//public class CategoryJdbcDaoTest {
//
//    private static final String NAME = "name";
//    private static final String ICON_NAME = "iconName";
//
//    private static final int FOUND_ID = 1;
//    private static final String FOUND_NAME = "Comida";
//    private static final String FOUND_ICON_NAME = "food";
//
//    @Autowired
//    private DataSource ds;
//
//    @Autowired
//    private CategoryDaoJpa categoryDao;
//
//    private JdbcTemplate jdbcTemplate;
//
//    @Before
//    public void setUp() {
//        jdbcTemplate = new JdbcTemplate(ds);
////        JdbcTestUtils.deleteFromTables(jdbcTemplate, "categories");
//    }
//
//    @Test
//    public void testCreate() {
//        final Category category = categoryDao.create(NAME, ICON_NAME);
//
//        assertNotNull(category);
//        assertEquals(NAME, category.getName());
//        assertEquals(ICON_NAME, category.getIconName());
//        assertEquals(7, JdbcTestUtils.countRowsInTable(jdbcTemplate, "categories"));
//    }
//
//    @Test
//    public void testFindById() {
//        final Category foundCategory = categoryDao.findById(FOUND_ID).orElse(null);
//
//        assertNotNull(foundCategory);
//        assertEquals(FOUND_ID, foundCategory.getId());
//        assertEquals(FOUND_NAME, foundCategory.getName());
//        assertEquals(FOUND_ICON_NAME, foundCategory.getIconName());
//    }
//
//    @Test
//    public void testFindByIdNotFound() {
//        final Category foundCategory = categoryDao.findById(100).orElse(null);
//
//        assertNull(foundCategory);
//    }
//
//    @Test
//    public void testFindByIdDifferentId() {
//        final Category category = categoryDao.create(NAME, ICON_NAME);
//        final Category foundCategory = categoryDao.findById(FOUND_ID).orElse(null);
//
//        assertNotNull(foundCategory);
//        assertNotEquals(category.getId(), foundCategory.getId());
//    }
//
//    @Test
//    public void testGetAll() {
//        final List<Category> categories = categoryDao.getAll();
//
//        assertEquals(6, categoryDao.getAll().size());
//        assertEquals(FOUND_ID, categories.getLast().getId());
//        assertEquals(FOUND_NAME, categories.getLast().getName());
//        assertEquals(FOUND_ICON_NAME, categories.getLast().getIconName());
//    }
//
//}
