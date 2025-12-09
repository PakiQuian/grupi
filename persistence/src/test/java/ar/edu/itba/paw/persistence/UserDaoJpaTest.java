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
        final User user = userDao.create("email7@test.com", "password7", "user7", "user7", location, false, true, "token_unique", null, false, 0, null, "en");
        em.flush();

        assertNotNull(user);
        assertEquals(7, JdbcTestUtils.countRowsInTable(jdbcTemplate, "users"));
        assertEquals("email7@test.com", user.getEmail());
        assertEquals("user7", user.getFirstName());
        assertEquals("user7", user.getLastName());
        assertFalse(user.getIsCompany());
        assertEquals("en", user.getPreferredLanguage());
    }

    @Test
    @Rollback
    public void testCreateCompanyUser() {
        final User user = userDao.create("company@test.com", "password", "Company", "Owner", location, true, true, null, null, false, 0, null, "en");
        em.flush();

        assertNotNull(user);
        assertTrue(user.getIsCompany());
        assertTrue(user.isValidated());
    }

    @Test
    @Rollback
    public void testEdit() {
        userDao.edit(1, "newFirstName", "newLastName", location, 0, null);
        em.flush();

        final Optional<User> user = userDao.findById(1);

        assertTrue(user.isPresent());
        assertEquals(1, user.get().getId());
        assertEquals("email1", user.get().getEmail());
        assertEquals("password1", user.get().getPassword());
        assertEquals("newFirstName", user.get().getFirstName());
        assertEquals("newLastName", user.get().getLastName());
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
        assertNull(user.get().getPasswordToken());
    }

    @Test
    @Rollback
    public void testUpdatePasswordToken() {
        userDao.updatePasswordToken(1, "new_password_token");
        em.flush();

        final Optional<User> user = userDao.findById(1);

        assertTrue(user.isPresent());
        assertEquals(1, user.get().getId());
        assertEquals("new_password_token", user.get().getPasswordToken());
    }

    @Test
    @Rollback
    public void testUpdateValidationToken() {
        userDao.updateValidationToken(1, "new_validation_token");
        em.flush();

        final Optional<User> user = userDao.findById(1);

        assertTrue(user.isPresent());
        assertEquals(1, user.get().getId());
        assertEquals("new_validation_token", user.get().getValidationToken());
    }

    @Test
    @Rollback
    public void testUpdatePreferredLanguage() {
        userDao.updatePreferredLanguage(1, "es");
        em.flush();

        final Optional<User> user = userDao.findById(1);

        assertTrue(user.isPresent());
        assertEquals(1, user.get().getId());
        assertEquals("es", user.get().getPreferredLanguage());
    }

    @Test
    @Rollback
    public void testValidateAccount() {
        userDao.validateAccount(5);
        em.flush();

        final Optional<User> user = userDao.findById(5);

        assertTrue(user.isPresent());
        assertEquals(5, user.get().getId());
        assertTrue(user.get().isValidated());
        assertNull(user.get().getValidationToken());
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
        assertEquals("a", user.get().getValidationToken());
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
        assertEquals("a", user.get().getValidationToken());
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
        assertEquals("a", user.get().getValidationToken());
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
        assertEquals("a", user.getValidationToken());
    }

    @Test
    @Rollback
    public void testFilterMultipleResults() {
        final QueryArguments conditions = new QueryArguments();

        final Paginator<User> users = userDao.filter(conditions, 0);

        // Should return all non-admin users (5 users)
        assertTrue(users.getTotalItems() >= 5);
        assertTrue(users.getList().size() >= 5);
    }

    @Test
    @Rollback
    public void testBlockLevelAndBlockedUntil() {
        final Location testLocation = new Location(1, "location1");
        final User blockedUser = userDao.create("blocked@test.com", "password", "Blocked", "User", testLocation, false, true, null, null, false, 2, null, "en");
        em.flush();

        final Optional<User> user = userDao.findByEmail("blocked@test.com");

        assertTrue(user.isPresent());
        assertEquals(2, user.get().getBlockLevel());
        assertNull(user.get().getBlockedUntil());
    }

}

