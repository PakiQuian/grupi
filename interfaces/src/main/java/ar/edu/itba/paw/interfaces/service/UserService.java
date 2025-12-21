package ar.edu.itba.paw.interfaces.service;

import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;

import java.util.Optional;

public interface UserService {

    User create(final String email, final String password, final String firstName, final String lastName, final String locationUri, final boolean isCompany, final String preferredLanguage);

    void edit(final int id, final String firstName, final String lastName, final Location location);

    void updatePassword(final String email, final String password);

    boolean checkPassword(final int id, final String password);

    void blockUser(final int id);

    void validateAccount(final int id);

    void resendValidationEmail(final int id);

    void recoverPassword(final int id, final String password);

    void sendRecoverPasswordToken(final String email);

    void updatePreferredLanguage(final int id, final String language);

    void patchUser(final int id, final String firstName, final String lastName, final String locationUri, final String password, final String language, final Integer blockLevel);

    Optional<User> getCurrentUser();

    Optional<User> findById(final int id);

    Optional<User> findByEmail(final String email);

    Paginator<User> filter(final String search, final Boolean validated, final int page);

    // Validation methods to avoid lazy loading issues
    boolean isSameLocation(final int userId, final String locationUri);

}
