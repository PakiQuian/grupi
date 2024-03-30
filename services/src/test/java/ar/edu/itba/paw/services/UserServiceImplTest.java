package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.models.User;
import java.util.Optional;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class UserServiceImplTest {

    private static final long ID = 1;
    private static final String USERNAME = "username";

    @InjectMocks
    private UserServiceImpl userService = new UserServiceImpl();

    @Mock
    private UserDao mockDao;

    @Test
    public void testCreate() {
        // 1. Precondiciones
        Mockito.when(mockDao.create(Mockito.eq(USERNAME))).thenReturn(new User(1, USERNAME));

        // 2. Ejercita la class under test
        User user = userService.create(USERNAME);

        // 3. Precondiciones - Assertions
        Assert.assertNotNull(user);
        Assert.assertEquals(USERNAME, user.getUsername());
    }

    @Test
    public void testFindByIdNonExisting() {
        // 1. Precondiciones
        Mockito.when(mockDao.findById(Mockito.anyLong())).thenReturn(Optional.empty());

        // 2. Ejercita la class under test
        Optional<User> maybeUser = userService.findById(1);

        // 3. Precondiciones - Assertions
        Assert.assertNotNull(maybeUser);
        Assert.assertFalse(maybeUser.isPresent());
    }

    @Test
    public void testFindByIdExisting() {
        // 1. Precondiciones
        Mockito.when(mockDao.findById(Mockito.eq(ID)))
                .thenReturn(Optional.of(new User(ID, USERNAME)));

        // 2. Ejercita la class under test
        Optional<User> maybeUser = userService.findById(ID);

        // 3. Precondiciones - Assertions
        Assert.assertNotNull(maybeUser);
        Assert.assertTrue(maybeUser.isPresent());
        Assert.assertEquals(ID, maybeUser.get().getId());
    }
}
