package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.User;

import java.util.Optional;

public interface UserService {

    User create(final String email, final String password, final String firstName, final String lastName, final Long companyId, final Long locationId);

    Optional<User> findById(final long id);

    Optional<User> findByEmail(final String email);

    void updatePassword(final String email, final String password);

}
