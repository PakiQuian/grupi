package ar.edu.itba.paw.interfaces.dao;

import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;

import java.util.Optional;

public interface UserDao {

    User create(final String email, final String password, final String firstName, final String lastName, final Location location, final String token);

    void edit(final int id, final String firstName, final String lastName, final Location location);

    void updatePassword(final String email, final String password);

    Optional<User> findById(final int id);

    Optional<User> findByEmail(final String email);

    void saveToken(String email, String token);

    Optional<User> findByToken(String token);
}
