package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.UserDao;
import ar.edu.itba.paw.interfaces.exception.UserNotFoundException;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.User;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@RunWith(MockitoJUnitRunner.class)
public class UserServiceImplTest {

    private final static int ID = 1;
    private final static String PASSWORD = "password";
    private final static String NEW_PASSWORD = "new password";
    private final static String FIRST_NAME = "first name";
    private final static String LAST_NAME = "last name";

    private final static String VALIDATE_TOKEN = "uuid:" + Instant.now().plus(24, ChronoUnit.HOURS).toEpochMilli() + ":v";
    private final static String VALIDATE_WRONG_TOKEN = "wronguuid:token:v";
    private final static String VALIDATE_EXPIRED_TOKEN = "uuid:"  + Instant.now().minus(24, ChronoUnit.HOURS).toEpochMilli() + ":v";

    private final static String PASSWORD_TOKEN = "uuid:" + Instant.now().plus(24, ChronoUnit.HOURS).toEpochMilli() + ":r";
    private final static String PASSWORD_WRONG_TOKEN = "wronguuid:token:r";
    private final static String PASSWORD_EXPIRED_TOKEN = "uuid:"  + Instant.now().minus(24, ChronoUnit.HOURS).toEpochMilli() + ":r";

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    private UserDao mockDao;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test(expected = UserNotFoundException.class)
    public void testEditException() {
        Mockito.when(mockDao.findById(ID)).thenReturn(Optional.empty());
        userService.edit(ID, FIRST_NAME, LAST_NAME, null);
    }

    @Test
    public void testChangePasswordUnsuccessful() {
        final User user = Mockito.spy(User.class);
        user.setPassword(PASSWORD);
        Mockito.when(mockDao.findById(ID)).thenReturn(Optional.of(user));

        boolean ret = userService.changePassword(ID, PASSWORD, NEW_PASSWORD);

        Assert.assertFalse(ret);
    }

    @Test
    public void testChangePasswordSuccessful() {
        final User user = Mockito.spy(User.class);
        user.setPassword(PASSWORD);
        Mockito.when(mockDao.findById(ID)).thenReturn(Optional.of(user));
        Mockito.when(passwordEncoder.encode(PASSWORD)).thenReturn(PASSWORD);
        Mockito.when(passwordEncoder.matches(PASSWORD, PASSWORD)).thenReturn(true);

        boolean ret = userService.changePassword(ID, PASSWORD, PASSWORD);

        Assert.assertTrue(ret);
    }

    @Test(expected = UserNotFoundException.class)
    public void testBlockUserException() {
        Mockito.when(mockDao.findById(ID)).thenReturn(Optional.empty());
        userService.blockUser(ID);
    }

    @Test(expected = IllegalStateException.class)
    public void testBlockUserUserBannedException() {
        final User user = Mockito.spy(User.class);
        user.setId(ID);
        user.setBlockLevel(4);

        Mockito.when(mockDao.findById(ID)).thenReturn(Optional.of(user));
        userService.blockUser(ID);
    }

    @Test
    public void testValidateAccountInvalidTokenNullToken() {
        UserService.ValidationType val = userService.validateAccount(null);
        Assert.assertEquals(UserService.ValidationType.INVALID_TOKEN, val);
    }

    @Test
    public void testValidateAccountInvalidTokenEmptyToken() {
        UserService.ValidationType val = userService.validateAccount("");
        Assert.assertEquals(UserService.ValidationType.INVALID_TOKEN, val);
    }

    @Test
    public void testValidateAccountInvalidTokenEmptyUser() {
        Mockito.when(mockDao.findByToken(VALIDATE_TOKEN)).thenReturn(Optional.empty());
        UserService.ValidationType val = userService.validateAccount(VALIDATE_TOKEN);
        Assert.assertEquals(UserService.ValidationType.INVALID_TOKEN, val);
    }

    @Test
    public void testValidateAccountAlreadyValidated() {
        final User user = Mockito.spy(User.class);
        user.setValidated(true);
        user.setToken(VALIDATE_TOKEN);

        Mockito.when(mockDao.findByToken(VALIDATE_TOKEN)).thenReturn(Optional.of(user));

        UserService.ValidationType val = userService.validateAccount(VALIDATE_TOKEN);
        Assert.assertEquals(UserService.ValidationType.VALIDATED, val);
    }

    @Test
    public void testValidateAccountInvalidTokenWrongToken() {
        final User user = Mockito.spy(User.class);
        user.setValidated(false);
        user.setToken(VALIDATE_TOKEN);

        Mockito.when(mockDao.findByToken(VALIDATE_WRONG_TOKEN)).thenReturn(Optional.of(user));

        UserService.ValidationType val = userService.validateAccount(VALIDATE_WRONG_TOKEN);
        Assert.assertEquals(UserService.ValidationType.INVALID_TOKEN, val);
    }

    @Test
    public void testValidateAccountExpiredToken() {
        final User user = Mockito.spy(User.class);
        user.setValidated(false);
        user.setToken(VALIDATE_EXPIRED_TOKEN);

        Mockito.when(mockDao.findByToken(VALIDATE_EXPIRED_TOKEN)).thenReturn(Optional.of(user));

        UserService.ValidationType val = userService.validateAccount(VALIDATE_EXPIRED_TOKEN);
        Assert.assertEquals(UserService.ValidationType.EXPIRED_TOKEN, val);
    }

    @Test
    public void testValidateAccountValidated() {
        final User user = Mockito.spy(User.class);
        user.setValidated(false);
        user.setToken(VALIDATE_TOKEN);

        Mockito.when(mockDao.findByToken(VALIDATE_TOKEN)).thenReturn(Optional.of(user));

        UserService.ValidationType val = userService.validateAccount(VALIDATE_TOKEN);
        Assert.assertEquals(UserService.ValidationType.VALIDATED, val);
    }

    @Test(expected = UserNotFoundException.class)
    public void testResendValidationEmailException() {
        Mockito.when(mockDao.findById(ID)).thenReturn(Optional.empty());
        userService.resendValidationEmail(ID);
    }

    @Test
    public void testRecoverPasswordInvalidTokenNullToken() {
        UserService.ValidationType val = userService.recoverPassword(null, PASSWORD);
        Assert.assertEquals(UserService.ValidationType.INVALID_TOKEN, val);
    }

    @Test
    public void testRecoverPasswordInvalidTokenEmptyToken() {
        UserService.ValidationType val = userService.recoverPassword("", PASSWORD);
        Assert.assertEquals(UserService.ValidationType.INVALID_TOKEN, val);
    }

    @Test
    public void testRecoverPasswordInvalidTokenWrongToken() {
        final User user = Mockito.spy(User.class);
        user.setToken(PASSWORD_TOKEN);

        Mockito.when(mockDao.findByToken(PASSWORD_WRONG_TOKEN)).thenReturn(Optional.empty());

        UserService.ValidationType val = userService.recoverPassword(PASSWORD_WRONG_TOKEN, PASSWORD);
        Assert.assertEquals(UserService.ValidationType.INVALID_TOKEN, val);
    }

    @Test
    public void testRecoverPasswordExpiredToken() {
        final User user = Mockito.spy(User.class);
        user.setToken(PASSWORD_EXPIRED_TOKEN);

        Mockito.when(mockDao.findByToken(PASSWORD_EXPIRED_TOKEN)).thenReturn(Optional.of(user));

        UserService.ValidationType val = userService.recoverPassword(PASSWORD_EXPIRED_TOKEN, PASSWORD);
        Assert.assertEquals(UserService.ValidationType.EXPIRED_TOKEN, val);
    }

    @Test
    public void testRecoverPasswordSuccessful() {
        final User user = Mockito.spy(User.class);
        user.setToken(PASSWORD_TOKEN);

        Mockito.when(mockDao.findByToken(PASSWORD_TOKEN)).thenReturn(Optional.of(user));
        Mockito.when(passwordEncoder.encode(PASSWORD)).thenReturn(PASSWORD);
        Mockito.when(passwordEncoder.matches(PASSWORD, PASSWORD)).thenReturn(true);

        UserService.ValidationType val = userService.recoverPassword(PASSWORD_TOKEN, PASSWORD);
        Assert.assertEquals(UserService.ValidationType.VALIDATED, val);
    }

}
