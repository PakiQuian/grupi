package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.models.querybuilder.QueryCondition;
import ar.edu.itba.paw.persistence.config.TestConfig;
import ar.edu.itba.paw.persistence.dao.UserDaoJpa;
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

import java.util.Optional;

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
    public void testEdit() {
        userDao.edit(1, "user1", "user1", location, 0, null);
        em.flush();

        final Optional<User> user = userDao.findById(1);

        assertTrue(user.isPresent());
        assertEquals(1, user.get().getId());
        assertEquals("email1", user.get().getEmail());
        assertEquals("password1", user.get().getPassword());
        assertEquals("user1", user.get().getFirstName());
        assertEquals("user1", user.get().getLastName());
        assertEquals("a", user.get().getToken());
    }

    @Test
    @Rollback
    public void testUpdatePassword() {
        userDao.updatePassword("email1", "new_password");
        em.flush();

        final Optional<User> user = userDao.findById(1);

        assertTrue(user.isPresent());
        assertEquals(1, user.get().getId());
        assertEquals("new_password", user.get().getPassword());
    }

    @Test
    @Rollback
    public void testUpdateToken() {
        userDao.updateToken(1, "new_token");
        em.flush();

        final Optional<User> user = userDao.findById(1);

        assertTrue(user.isPresent());
        assertEquals(1, user.get().getId());
        assertEquals("new_token", user.get().getToken());
    }

    @Test
    @Rollback
    public void testValidateAccount() {
        userDao.validateAccount(1);
        em.flush();

        final Optional<User> user = userDao.findById(1);

        assertTrue(user.isPresent());
        assertEquals(1, user.get().getId());
        assertTrue(user.get().isValidated());
        assertNull(user.get().getToken());
    }

    @Test
    @Rollback
    public void testFindById() {
        final Optional<User> user = userDao.findById(1);

        assertTrue(user.isPresent());
        assertEquals(1, user.get().getId());
        assertEquals("email1", user.get().getEmail());
        assertEquals("password1", user.get().getPassword());
        assertEquals("user1", user.get().getFirstName());
        assertEquals("user1", user.get().getLastName());
        assertEquals("a", user.get().getToken());
    }

    @Test
    @Rollback
    public void testFindByIdNonExisting() {
        final Optional<User> user = userDao.findById(NON_EXISTING_USER_ID);

        assertFalse(user.isPresent());
    }

    @Test
    @Rollback
    public void testFindByEmail() {
        final Optional<User> user = userDao.findByEmail("email1");

        assertTrue(user.isPresent());
        assertEquals(1, user.get().getId());
        assertEquals("email1", user.get().getEmail());
        assertEquals("password1", user.get().getPassword());
        assertEquals("user1", user.get().getFirstName());
        assertEquals("user1", user.get().getLastName());
        assertEquals("a", user.get().getToken());
    }

    @Test
    @Rollback
    public void testFindByEmailNonExisting() {
        final User user = userDao.findByEmail("non_existing_email").orElse(null);

        assertNull(user);
    }

    @Test
    @Rollback
    public void testFindByToken() {
        final Optional<User> user = userDao.findByToken("a");

        assertTrue(user.isPresent());
        assertEquals(1, user.get().getId());
        assertEquals("email1", user.get().getEmail());
        assertEquals("password1", user.get().getPassword());
        assertEquals("user1", user.get().getFirstName());
        assertEquals("user1", user.get().getLastName());
        assertEquals("a", user.get().getToken());
    }

    @Test
    @Rollback
    public void testFindByTokenNonExisting() {
        final User user = userDao.findByToken("non_existing_token").orElse(null);

        assertNull(user);
    }

    @Test
    @Rollback
    public void testFilter() {
        final QueryArguments conditions = new QueryArguments();
        conditions.put("full_name", "user1 user1", QueryCondition.ILIKE, false);

        final Paginator<User> users = userDao.filter(conditions, 0);

        assertEquals(1, users.getTotalItems());
        assertEquals(1, users.getList().size());

        final User user = users.getList().getFirst();

        assertEquals(1, user.getId());
        assertEquals("email1", user.getEmail());
        assertEquals("password1", user.getPassword());
        assertEquals("user1", user.getFirstName());
        assertEquals("user1", user.getLastName());
        assertEquals("a", user.getToken());
    }

}