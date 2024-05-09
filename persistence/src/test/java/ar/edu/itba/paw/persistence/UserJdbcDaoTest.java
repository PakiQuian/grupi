package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistence.dao.UserJdbcDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;

import javax.sql.DataSource;

import static org.junit.Assert.*;

// TODO: rehacer con sql que prearme el entorno
//@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(classes = TestConfig.class)
//public class UserJdbcDaoTest {
//
//    private final static String EMAIL = "email";
//    private final static String PASSWORD = "password";
//    private final static String FIRST_NAME = "first name";
//    private final static String LAST_NAME = "last name";
//    private final static Integer COMPANY_ID = null;
//    private final static Integer LOCATION_ID = null;
//
//    @Autowired
//    private DataSource ds;
//
//    @Autowired
//    private UserJdbcDao customerDao;
//
//    private JdbcTemplate jdbcTemplate;
//
//    @Before
//    public void setUp() {
//        jdbcTemplate = new JdbcTemplate(ds);
//        JdbcTestUtils.deleteFromTables(jdbcTemplate, "users", "locations");
//    }
//
//    @Test
//    public void testCreate() {
//
//        final User user = customerDao.create(EMAIL, PASSWORD, FIRST_NAME, LAST_NAME, COMPANY_ID, LOCATION_ID);
//
//        assertNotNull(user);
//        assertEquals(EMAIL, user.getEmail());
//        assertEquals(PASSWORD, user.getPassword());
//        assertEquals(FIRST_NAME, user.getFirstName());
//        assertEquals(LAST_NAME, user.getLastName());
//        assertEquals(COMPANY_ID, user.getCompanyId());
//        assertEquals(LOCATION_ID, user.getLocationId());
//        assertEquals(1, JdbcTestUtils.countRowsInTable(jdbcTemplate, "users"));
//    }
//
//    @Test
//    public void testFindById() {
//        final User user = customerDao.create(EMAIL, PASSWORD, FIRST_NAME, LAST_NAME, COMPANY_ID, LOCATION_ID);
//        final User foundUser = customerDao.findById(user.getId()).orElse(null);
//
//        assertNotNull(foundUser);
//        assertEquals(user.getId(), foundUser.getId());
//        assertEquals(user.getEmail(), foundUser.getEmail());
//        assertEquals(user.getPassword(), foundUser.getPassword());
//        assertEquals(user.getFirstName(), foundUser.getFirstName());
//        assertEquals(user.getLastName(), foundUser.getLastName());
//        assertEquals(user.getCompanyId(), foundUser.getCompanyId());
//        assertEquals(user.getLocationId(), foundUser.getLocationId());
//    }
//
//    @Test
//    public void testFindByIdNotFound() {
//        final User foundUser = customerDao.findById(1).orElse(null);
//
//        assertNull(foundUser);
//    }
//
//    @Test
//    public void testFindByIdNotFoundDifferentId() {
//        final User user = customerDao.create(EMAIL, PASSWORD, FIRST_NAME, LAST_NAME, COMPANY_ID, LOCATION_ID);
//        final User foundUser = customerDao.findById(user.getId() + 1).orElse(null);
//
//        assertNull(foundUser);
//    }
//
//    @Test
//    public void testFindByEmail() {
//        final User user = customerDao.create(EMAIL, PASSWORD, FIRST_NAME, LAST_NAME, COMPANY_ID, LOCATION_ID);
//        final User foundUser = customerDao.findByEmail(user.getEmail()).orElse(null);
//
//        assertNotNull(foundUser);
//        assertEquals(user.getId(), foundUser.getId());
//        assertEquals(user.getEmail(), foundUser.getEmail());
//        assertEquals(user.getPassword(), foundUser.getPassword());
//        assertEquals(user.getFirstName(), foundUser.getFirstName());
//        assertEquals(user.getLastName(), foundUser.getLastName());
//        assertEquals(user.getCompanyId(), foundUser.getCompanyId());
//        assertEquals(user.getLocationId(), foundUser.getLocationId());
//    }
//
//    @Test
//    public void testFindByEmailNotFound() {
//        final User foundUser = customerDao.findByEmail(EMAIL).orElse(null);
//
//        assertNull(foundUser);
//    }
//
//    @Test
//    public void testFindByEmailNotFoundDifferentEmail() {
//        customerDao.create(EMAIL, PASSWORD, FIRST_NAME, LAST_NAME, COMPANY_ID, LOCATION_ID);
//        final User foundUser = customerDao.findByEmail("AAA").orElse(null);
//
//        assertNull(foundUser);
//    }
//
//    @Test
//    public void testUpdatePassword() {
//        final User user = customerDao.create(EMAIL, PASSWORD, FIRST_NAME, LAST_NAME, COMPANY_ID, LOCATION_ID);
//        final String newPassword = "new password";
//        customerDao.updatePassword(user.getEmail(), newPassword);
//        final User foundUser = customerDao.findByEmail(user.getEmail()).orElse(null);
//
//        assertNotNull(foundUser);
//        assertEquals(user.getId(), foundUser.getId());
//        assertEquals(user.getEmail(), foundUser.getEmail());
//        assertEquals(newPassword, foundUser.getPassword());
//        assertEquals(user.getFirstName(), foundUser.getFirstName());
//        assertEquals(user.getLastName(), foundUser.getLastName());
//        assertEquals(user.getCompanyId(), foundUser.getCompanyId());
//        assertEquals(user.getLocationId(), foundUser.getLocationId());
//    }
//
//}
