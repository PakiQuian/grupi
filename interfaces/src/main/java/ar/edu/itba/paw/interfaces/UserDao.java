package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.User;
import java.util.Optional;

/**
 * User Data Access Object
 */
public interface UserDao {

    public Optional<User> findById(long id);

    public User create(final String username);
}
