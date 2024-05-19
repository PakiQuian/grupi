package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.persistence.dao.LocationDaoJpa;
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
//@Sql(value = "classpath:locations.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
//public class LocationJdbcDaoTest {
//
//    private static final String NAME = "name";
//
//    private static final int FOUND_ID = 1;
//    private static final String FOUND_NAME = "La Matanza";
//
//    private static final int ORDERED_ID = 4;
//    private static final String ORDERED_NAME = "Adrogué";
//
//    @Autowired
//    private DataSource ds;
//
//    @Autowired
//    private LocationDaoJpa locationJdbcDao;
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
//        final Location location = locationJdbcDao.create(NAME);
//
//        assertNotNull(location);
//        assertEquals(NAME, location.getName());
//        assertEquals(14, JdbcTestUtils.countRowsInTable(jdbcTemplate, "locations"));
//    }
//
//    @Test
//    public void testFindById() {
//        final Location foundLocation = locationJdbcDao.findById(FOUND_ID).orElse(null);
//
//        assertNotNull(foundLocation);
//        assertEquals(FOUND_ID, foundLocation.getId());
//        assertEquals(FOUND_NAME, foundLocation.getName());
//    }
//
//    @Test
//    public void testFindByIdNotFound() {
//        final Location foundLocation = locationJdbcDao.findById(100).orElse(null);
//
//        assertNull(foundLocation);
//    }
//
//    @Test
//    public void testFindByIdDifferentId() {
//        final Location location = locationJdbcDao.create(NAME);
//        final Location foundLocation = locationJdbcDao.findById(FOUND_ID).orElse(null);
//
//        assertNotNull(foundLocation);
//        assertNotEquals(location.getId(), foundLocation.getId());
//    }
//
//    @Test
//    public void testGetAll() {
//        final List<Location> locations = locationJdbcDao.getAll();
//
//        assertEquals(13, locationJdbcDao.getAll().size());
//        assertEquals(ORDERED_ID, locations.getFirst().getId());
//        assertEquals(ORDERED_NAME, locations.getFirst().getName());
//    }
//
//}
