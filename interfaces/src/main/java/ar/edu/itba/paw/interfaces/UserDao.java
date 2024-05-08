package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.User;

import java.util.Optional;

public interface UserDao {

    User create(final String email, final String password, final String firstName, final String lastName, final Integer companyId, final Integer locationId);

    Optional<User> findById(final int id);

    Optional<User> findByEmail(final String email);

    void updatePassword(final String email, final String password);

    void edit(final int id, final String firstName, final String lastName, final Integer companyId, final Integer locationId);


    void editUser(int id, String firstName, String lastName, Integer locationId);
}
