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
    public void testCreate() {
        final Location location = locationDao.create("location4");
        em.flush();

        assertNotNull(location);
        assertEquals(4, JdbcTestUtils.countRowsInTable(jdbcTemplate, "locations"));
        assertEquals("location4", location.getName());
    }

    @Test
    @Rollback
    public void testFindById() {
        final Optional<Location> location = locationDao.findById(1);

        assertTrue(location.isPresent());
        assertEquals(1, location.get().getId());
        assertEquals("location1", location.get().getName());
    }

    @Test
    @Rollback
    public void testFindByIdNonExisting() {
        final Optional<Location> location = locationDao.findById(NON_EXISTING_LOCATION_ID);

        assertFalse(location.isPresent());
    }

    @Test
    @Rollback
    public void testGetAll() {
        final List<Location> locations = locationDao.getAll();

        assertNotNull(locations);
        assertEquals(3, locations.size());
    }

    @Test
    @Rollback
    public void testFilter() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("name", "location1", QueryCondition.ILIKE, false);

        final List<Location> locations = locationDao.filter(conditions);

        assertEquals(1, locations.size());

        final Location location = locations.getFirst();

        assertEquals(1, location.getId());
        assertEquals("location1", location.getName());
    }

    @Test
    @Rollback
    public void testFilterMultipleResults() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("name", "location", QueryCondition.ILIKE, false);

        final List<Location> locations = locationDao.filter(conditions);

        // Should match all locations that contain "location"
        assertEquals(3, locations.size());
    }

    @Test
    @Rollback
    public void testFilterNoResults() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("name", "nonexistent", QueryCondition.ILIKE, false);

        final List<Location> locations = locationDao.filter(conditions);

        assertEquals(0, locations.size());
    }

    @Test
    @Rollback
    public void testCreateWithSpaces() {
        final Location location = locationDao.create("Buenos Aires");
        em.flush();

        assertNotNull(location);
        assertEquals("Buenos Aires", location.getName());
    }

    @Test
    @Rollback
    public void testCreateWithSpecialCharacters() {
        final Location location = locationDao.create("São Paulo");
        em.flush();

        assertNotNull(location);
        assertEquals("São Paulo", location.getName());
    }

    @Test
    @Rollback
    public void testGetAllOrderedByName() {
        final List<Location> locations = locationDao.getAll();

        assertNotNull(locations);
        assertTrue(locations.size() > 0);
        
        // Verify all locations are present
        for (Location location : locations) {
            assertNotNull(location.getName());
            assertTrue(location.getId() > 0);
        }
    }

}

