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
}

// TODO: reimplementar estos tests
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//@Sql(value = "classpath:inserts.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
//@Transactional
//public class UserDaoJpaTest {
//
//    private final static String EMAIL = "email";
//    private final static String PASSWORD = "passwordrandom";
//    private final static String FIRST_NAME = "first name";
//    private final static String LAST_NAME = "last name";
//    private final static Integer COMPANY_ID = null;
//    private final static Integer LOCATION_ID = null;
//
//    private static final int FOUND_ID = 1;
//    private static final String FOUND_EMAIL = "testuser@email.com";
//    private static final String FOUND_PASSWORD = "password";
//    private static final String FOUND_FIRST_NAME = "Test";
//    private static final String FOUND_LAST_NAME = "User";
//    private static final Integer FOUND_COMPANY_ID = null;
//    private static final Integer FOUND_LOCATION_ID = 1;
//
//    private static final int FOUND_COMPANY_OWNER_ID = 2;
//    private static final String FOUND_COMPANY_OWNER_EMAIL = "testcompany@email.com";
//    private static final String FOUND_COMPANY_OWNER_PASSWORD = "password";
//    private static final String FOUND_COMPANY_OWNER_FIRST_NAME = "Test";
//    private static final String FOUND_COMPANY_OWNER_LAST_NAME = "Company";
//    private static final Integer FOUND_COMPANY_OWNER_COMPANY_ID = 1;
//    private static final Integer FOUND_COMPANY_OWNER_LOCATION_ID = 1;
//
//    @PersistenceContext
//    private EntityManager entityManager;
//
//    @Autowired
//    private DataSource ds;
//
//    @Autowired
//    private UserDaoJpa userDao;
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
//        final User user = userDao.create(EMAIL, PASSWORD, FIRST_NAME, LAST_NAME, COMPANY_ID, LOCATION_ID);
//        entityManager.flush();
//
//        assertNotNull(user);
//        assertEquals(EMAIL, user.getEmail());
//        assertEquals(PASSWORD, user.getPassword());
//        assertEquals(FIRST_NAME, user.getFirstName());
//        assertEquals(LAST_NAME, user.getLastName());
//        assertEquals(COMPANY_ID, user.getCompanyId());
//        assertEquals(LOCATION_ID, user.getLocationId());
//        assertEquals(3, JdbcTestUtils.countRowsInTable(jdbcTemplate, "users"));
//    }
//
//    @Test
//    public void testFindById() {
//        final User foundUser = userDao.findById(FOUND_ID).orElse(null);
//
//        assertNotNull(foundUser);
//        assertEquals(FOUND_ID, foundUser.getId());
//        assertEquals(FOUND_EMAIL, foundUser.getEmail());
//        assertEquals(FOUND_PASSWORD, foundUser.getPassword());
//        assertEquals(FOUND_FIRST_NAME, foundUser.getFirstName());
//        assertEquals(FOUND_LAST_NAME, foundUser.getLastName());
//        assertEquals(FOUND_COMPANY_ID, foundUser.getCompanyId());
//        assertEquals(FOUND_LOCATION_ID, foundUser.getLocationId());
//    }
//
//    @Test
//    public void testFindByIdNotFound() {
//        final User foundUser = userDao.findById(100).orElse(null);
//
//        assertNull(foundUser);
//    }
//
//    @Test
//    public void testFindByIdDifferentId() {
//        final User user = userDao.create(EMAIL, PASSWORD, FIRST_NAME, LAST_NAME, COMPANY_ID, LOCATION_ID);
//        entityManager.flush();
//
//        final User foundUser = userDao.findById(FOUND_ID).orElse(null);
//
//        assertNotNull(foundUser);
//        assertNotEquals(user.getId(), foundUser.getId());
//    }
//
//    @Test
//    public void testFindByEmail() {
//        final User foundUser = userDao.findByEmail(FOUND_COMPANY_OWNER_EMAIL).orElse(null);
//
//        assertNotNull(foundUser);
//        assertEquals(FOUND_COMPANY_OWNER_ID, foundUser.getId());
//        assertEquals(FOUND_COMPANY_OWNER_EMAIL, foundUser.getEmail());
//        assertEquals(FOUND_COMPANY_OWNER_PASSWORD, foundUser.getPassword());
//        assertEquals(FOUND_COMPANY_OWNER_FIRST_NAME, foundUser.getFirstName());
//        assertEquals(FOUND_COMPANY_OWNER_LAST_NAME, foundUser.getLastName());
//        assertEquals(FOUND_COMPANY_OWNER_COMPANY_ID, foundUser.getCompanyId());
//        assertEquals(FOUND_COMPANY_OWNER_LOCATION_ID, foundUser.getLocationId());
//    }
//
//    @Test
//    public void testFindByEmailNotFound() {
//        final User foundUser = userDao.findByEmail(EMAIL).orElse(null);
//
//        assertNull(foundUser);
//    }
//
//    @Test
//    public void testFindByEmailNotFoundDifferentEmail() {
//        userDao.create(EMAIL, PASSWORD, FIRST_NAME, LAST_NAME, COMPANY_ID, LOCATION_ID);
//        entityManager.flush();
//
//        final User foundUser = userDao.findByEmail("AAA").orElse(null);
//
//        assertNull(foundUser);
//    }
//
//    @Test
//    public void testUpdatePassword() {
//        userDao.updatePassword(FOUND_EMAIL, PASSWORD);
//        entityManager.flush();
//
//        final User foundUser = userDao.findByEmail(FOUND_EMAIL).orElse(null);
//
//        assertNotNull(foundUser);
//        assertEquals(PASSWORD, foundUser.getPassword());
//    }
//
//}
