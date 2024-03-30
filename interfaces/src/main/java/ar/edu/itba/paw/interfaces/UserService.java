package ar.edu.itba.paw.interfaces;

import java.util.Optional;
import ar.edu.itba.paw.models.User;

public interface UserService {

    public Optional<User> findById(long id);

    public User create(String username);
}
