package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;

import java.util.Optional;

public interface UserService {

    enum ValidationType {VALIDATED, INVALID_TOKEN, EXPIRED_TOKEN};

    User create(final String email, final String password, final String firstName, final String lastName, final Location location);

    void edit(final int id, final String firstName, final String lastName, final Location location);

    boolean changePassword(final int id, final String oldPassword, final String newPassword);

    void updatePassword(final String email, final String password);

    boolean checkPassword(final int id, final String password);

    void blockUser(final int id);

    ValidationType validateAccount(final String token);

    void resendValidationEmail(final int id);

    ValidationType recoverPassword(final String token, final String password);

    void sendRecoverPasswordToken(final String email);

    Optional<User> getCurrentUser();

    Optional<User> findById(final int id);

    Optional<User> findByEmail(final String email);

    Paginator<User> filter(final QueryArguments conditions, final int page);

}
