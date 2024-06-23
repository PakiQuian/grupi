package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.persistence.config.TestConfig;
import ar.edu.itba.paw.persistence.dao.CategoryDaoJpa;
import ar.edu.itba.paw.persistence.dao.UserDaoJpa;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;

import static org.junit.Assert.*;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
@Transactional
public class UserDaoJpaTest {

    private static final int NON_EXISTING_USER_ID = 30;

    @Autowired
    private DataSource ds;

    @Autowired
    private UserDaoJpa userDao;

    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager em;

    private Location location;

    @Before
    public void setUp() {
        jdbcTemplate = new JdbcTemplate(ds);
        location = new Location(1, "location1");
    }

    @Test
    @Rollback
    public void testCreate() {
        final User user = userDao.create("email7", "password7", "user1", "user1", location, true, "token_unico", false, 0, null);
        em.flush();

        assertNotNull(user);
        assertEquals(7, JdbcTestUtils.countRowsInTable(jdbcTemplate, "users"));
    }

    @Test
    @Rollback
    public void testFindById() {
        final User user = userDao.findById(1).orElse(null);

        assertNotNull(user);
        assertEquals(1, user.getId());
        assertEquals("email1", user.getEmail());
        assertEquals("password1", user.getPassword());
        assertEquals("user1", user.getFirstName());
        assertEquals("user1", user.getLastName());
        assertEquals("a", user.getToken());
    }

    @Test
    @Rollback
    public void testFindByIdNonExisting() {
        final User user = userDao.findById(NON_EXISTING_USER_ID).orElse(null);

        assertNull(user);
    }

    @Test
    @Rollback
    public void testFindByEmail() {
        final User user = userDao.findByEmail("email1").orElse(null);

        assertNotNull(user);
        assertEquals(1, user.getId());
        assertEquals("email1", user.getEmail());
        assertEquals("password1", user.getPassword());
        assertEquals("user1", user.getFirstName());
        assertEquals("user1", user.getLastName());
        assertEquals("a", user.getToken());
    }

    @Test
    @Rollback
    public void testFindByEmailNonExisting() {
        final User user = userDao.findByEmail("non_existing_email").orElse(null);

        assertNull(user);
    }

}