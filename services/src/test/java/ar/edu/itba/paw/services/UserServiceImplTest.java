package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.models.User;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

@RunWith(MockitoJUnitRunner.class)
public class UserServiceImplTest {

    private final static int ID = 1;
    private final static String EMAIL = "email";
    private final static String PASSWORD = "password";
    private final static String FIRST_NAME = "first name";
    private final static String LAST_NAME = "last name";
    private final static Integer COMPANY_ID = 1;
    private final static Integer LOCATION_ID = 1;

    @InjectMocks
    private UserServiceImpl userService = new UserServiceImpl();

    @Mock
    private UserDao mockDao;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    public void testCreateCustomer() {

        Mockito.when(passwordEncoder.encode(Mockito.eq(PASSWORD))).thenReturn(PASSWORD);

        Mockito.when(mockDao.create(Mockito.eq(EMAIL), Mockito.eq(PASSWORD), Mockito.eq(FIRST_NAME), Mockito.eq(LAST_NAME), Mockito.eq(COMPANY_ID), Mockito.eq(LOCATION_ID)))
                .thenReturn(new User(ID, EMAIL, PASSWORD, FIRST_NAME, LAST_NAME, COMPANY_ID, LOCATION_ID));


        User maybeUser = userService.create(EMAIL, PASSWORD, FIRST_NAME, LAST_NAME, COMPANY_ID, LOCATION_ID);

        Assert.assertNotNull(maybeUser);
        Assert.assertEquals(ID, maybeUser.getId());
        Assert.assertEquals(EMAIL, maybeUser.getEmail());
        Assert.assertEquals(passwordEncoder.encode(PASSWORD), maybeUser.getPassword());
        Assert.assertEquals(FIRST_NAME, maybeUser.getFirstName());
        Assert.assertEquals(LAST_NAME, maybeUser.getLastName());
        Assert.assertEquals(COMPANY_ID, maybeUser.getCompanyId());
        Assert.assertEquals(LOCATION_ID, maybeUser.getLocationId());
    }

    @Test
    public void testFindById() {
        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.of(new User(ID, EMAIL, PASSWORD, FIRST_NAME, LAST_NAME, COMPANY_ID, LOCATION_ID)));

        Optional<User> maybeCustomer = userService.findById(ID);

        Assert.assertNotNull(maybeCustomer);
        Assert.assertTrue(maybeCustomer.isPresent());
        Assert.assertEquals(ID, maybeCustomer.get().getId());
        Assert.assertEquals(EMAIL, maybeCustomer.get().getEmail());
        Assert.assertEquals(PASSWORD, maybeCustomer.get().getPassword());
        Assert.assertEquals(FIRST_NAME, maybeCustomer.get().getFirstName());
        Assert.assertEquals(LAST_NAME, maybeCustomer.get().getLastName());
        Assert.assertEquals(COMPANY_ID, maybeCustomer.get().getCompanyId());
        Assert.assertEquals(LOCATION_ID, maybeCustomer.get().getLocationId());
    }

    @Test
    public void testFindByIdNotFound() {
        Mockito.when(mockDao.findById(Mockito.eq(ID))).thenReturn(Optional.empty());

        Optional<User> maybeCustomer = userService.findById(ID);

        Assert.assertNotNull(maybeCustomer);
        Assert.assertFalse(maybeCustomer.isPresent());
    }

    @Test
    public void testFindByEmail() {
        Mockito.when(mockDao.findByEmail(Mockito.eq(EMAIL))).thenReturn(Optional.of(new User(ID, EMAIL, PASSWORD, FIRST_NAME, LAST_NAME, COMPANY_ID, LOCATION_ID)));

        Optional<User> maybeCustomer = userService.findByEmail(EMAIL);

        Assert.assertNotNull(maybeCustomer);
        Assert.assertTrue(maybeCustomer.isPresent());
        Assert.assertEquals(ID, maybeCustomer.get().getId());
        Assert.assertEquals(EMAIL, maybeCustomer.get().getEmail());
        Assert.assertEquals(PASSWORD, maybeCustomer.get().getPassword());
        Assert.assertEquals(FIRST_NAME, maybeCustomer.get().getFirstName());
        Assert.assertEquals(LAST_NAME, maybeCustomer.get().getLastName());
        Assert.assertEquals(COMPANY_ID, maybeCustomer.get().getCompanyId());
        Assert.assertEquals(LOCATION_ID, maybeCustomer.get().getLocationId());
    }

    @Test
    public void testFindByEmailNotFound() {
        Mockito.when(mockDao.findByEmail(Mockito.eq(EMAIL))).thenReturn(Optional.empty());

        Optional<User> maybeCustomer = userService.findByEmail(EMAIL);

        Assert.assertNotNull(maybeCustomer);
        Assert.assertFalse(maybeCustomer.isPresent());
    }

    //TODO: Fix this test
//    @Test
//    public void testUpdatePassword() {
//        Mockito.when(passwordEncoder.encode(Mockito.eq(PASSWORD))).thenReturn(PASSWORD);
//
//        Mockito.when(mockDao.updatePassword(Mockito.eq(EMAIL), Mockito.eq(PASSWORD))).thenReturn(void);
//
//        userService.updatePassword(EMAIL, PASSWORD);
//
//        Assert.
//    }
}
