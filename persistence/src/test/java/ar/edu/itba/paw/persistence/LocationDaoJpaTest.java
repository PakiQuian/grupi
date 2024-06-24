package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.persistence.config.TestConfig;
import ar.edu.itba.paw.persistence.dao.LocationDaoJpa;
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
public class LocationDaoJpaTest {

    private static final int NON_EXISTING_LOCATION_ID = 30;

    @Autowired
    private DataSource ds;

    @Autowired
    private LocationDaoJpa locationDao;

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
        final Optional<Location> location = locationDao.findById(1);
        em.flush();

        assertTrue(location.isPresent());
        assertEquals(1, location.get().getId());
        assertEquals("location1", location.get().getName());
    }

    @Test
    @Rollback
    public void testFindByIdNotFound() {
        final Optional<Location> location = locationDao.findById(NON_EXISTING_LOCATION_ID);
        em.flush();

        assertFalse(location.isPresent());
    }

    @Test
    @Rollback
    public void testGetAll() {
        final List<Location> locations = locationDao.getAll();
        em.flush();

        assertEquals(3, locations.size());
        assertEquals(1, locations.getFirst().getId());
        assertEquals("location1", locations.getFirst().getName());
        assertEquals(2, locations.get(1).getId());
        assertEquals("location2", locations.get(1).getName());
        assertEquals(3, locations.get(2).getId());
        assertEquals("location3", locations.get(2).getName());
    }

    @Test
    @Rollback
    public void testFilter() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("name", "location1", QueryCondition.ILIKE, false);

        final List<Location> locations = locationDao.filter(conditions);
        em.flush();

        assertEquals(1, locations.size());
        assertEquals(1, locations.getFirst().getId());
        assertEquals("location1", locations.getFirst().getName());
    }

    @Test
    @Rollback
    public void testFilterNonExisting() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("name", "location4", QueryCondition.ILIKE, false);
        final List<Location> locations = locationDao.filter(conditions);
        em.flush();

        assertTrue(locations.isEmpty());
    }

    @Test
    @Rollback
    public void testFilterMultipleConditions() {
        QueryArguments conditions = new QueryArguments();
        conditions.put("id", 1, QueryCondition.EQUALS, false);
        conditions.put("name", "location1", QueryCondition.ILIKE, false);
        final List<Location> locations = locationDao.filter(conditions);
        em.flush();

        assertEquals(1, locations.size());
        assertEquals(1, locations.getFirst().getId());
        assertEquals("location1", locations.getFirst().getName());
    }

    @Test
    @Rollback
    public void testFilterMultipleConditionsNonExisting() {
        QueryArguments conditions = new QueryArguments();
        conditions.put("id", 1, QueryCondition.EQUALS, false);
        conditions.put("name", "location2", QueryCondition.ILIKE, false);
        final List<Location> locations = locationDao.filter(conditions);
        em.flush();

        assertTrue(locations.isEmpty());
    }

    @Test
    @Rollback
    public void testFilterMultipleResponse() {
        QueryArguments conditions = new QueryArguments();
        conditions.put("name", "location1", QueryCondition.ILIKE, true);
        conditions.put("id", 2, QueryCondition.EQUALS, false);
        final List<Location> locations = locationDao.filter(conditions);
        em.flush();

        assertEquals(2, locations.size());
        assertEquals(1, locations.getFirst().getId());
        assertEquals("location1", locations.getFirst().getName());
        assertEquals(2, locations.get(1).getId());
        assertEquals("location2", locations.get(1).getName());
    }
}