package ar.edu.itba.paw.interfaces.dao;

import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface UserDao {

    User create(final String email, final String password, final String firstName, final String lastName, final Location location, final boolean validated, final String token, final boolean admin, final int blockLevel, final Date blockedUntil);

    void edit(final int id, final String firstName, final String lastName, final Location location, int blockLevel, Date blockedUntil);

    void updatePassword(final String email, final String password);

    void updateToken(final int id, final String token);

    void validateAccount(final int id);

    Optional<User> findById(final int id);

    Optional<User> findByEmail(final String email);

    Optional<User> findByToken(final String token);

    Paginator<User> filter(final QueryArguments conditions, final int page);

}
