package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.UserDao;
import ar.edu.itba.paw.interfaces.exception.LocationNotFoundException;
import ar.edu.itba.paw.interfaces.exception.UserNotFoundException;
import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.interfaces.service.LocationService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;
import java.util.Random;

@Service
public class UserServiceImpl implements UserService {

    private final UserDao userDao;
    private final LocationService locationService;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(final UserDao userDao, final LocationService locationService, final EmailService emailService) {
        this.userDao = userDao;
        this.locationService = locationService;
        this.emailService = emailService;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Transactional
    @Override
    public User create(final String email, final String password, final String firstName, final String lastName, final String locationUri, final boolean isCompany, final String preferredLanguage) {
        final int locationId = extractIdFromUri(locationUri);
        final Location location = locationService.findById(locationId).orElseThrow(LocationNotFoundException::new);
        final String lang = ("es".equals(preferredLanguage) || "en".equals(preferredLanguage)) ? preferredLanguage : "en";
        final User user = userDao.create(email, passwordEncoder.encode(password), firstName, lastName, location, isCompany, false, generateToken(24), null, false, 0, null, lang);
        emailService.sendUserRegisterEmail(user, LocaleContextHolder.getLocale());
        return user;
    }

    @Transactional
    @Override
    public void edit(final int id, final String firstName, final String lastName, final Location location) {
        User user = userDao.findById(id).orElseThrow(UserNotFoundException::new);
        userDao.edit(id, firstName, lastName, location, user.getBlockLevel(), user.getBlockedUntil());
    }

    @Transactional
    @Override
    public void updatePassword(final String email, final String password) {
        userDao.updatePassword(email, passwordEncoder.encode(password));
    }

    @Transactional(readOnly = true)
    @Override
    public boolean checkPassword(final int id, final String password) {
        final Optional<User> user = userDao.findById(id);
        return user.isPresent() && passwordEncoder.matches(password, user.get().getPassword());
    }

    @Transactional
    @Override
    public void blockUser(final int id) {
        User user = userDao.findById(id).orElseThrow(UserNotFoundException::new);
        int blockLevel = user.getBlockLevel() + 1;

        Date blockedUntil = switch (blockLevel) {
            case 1 -> Date.from(Instant.now().plusSeconds(7 * 24 * 60 * 60));
            case 2 -> Date.from(Instant.now().plusSeconds(2 * 7 * 24 * 60 * 60));
            case 3 -> Date.from(Instant.now().plusSeconds(4 * 7 * 24 * 60 * 60));
            case 4 -> null;
            default -> throw new IllegalStateException("Unexpected value: " + blockLevel);
        };

        userDao.edit(id, user.getFirstName(), user.getLastName(), user.getLocation(), blockLevel, blockedUntil);
    }

    @Transactional
    @Override
    public void validateAccount(final int id) {
        userDao.validateAccount(id);
    }

    @Transactional
    @Override
    public void resendValidationEmail(final int id) {
        final Optional<User> user = userDao.findById(id);
        if (user.isEmpty() || user.get().isValidated())
            return;
        userDao.updateValidationToken(user.get().getId(), generateToken(24));
        emailService.sendValidationTokenEmail(user.get(), LocaleContextHolder.getLocale());
    }

    @Transactional
    @Override
    public void recoverPassword(final int id, final String password) {
        if (password == null || password.isEmpty())
            throw new IllegalArgumentException("exception.IllegalArgumentException.updatePassword");
        final Optional<User> user = userDao.findById(id);
        if (user.isEmpty())
            throw new UserNotFoundException();
        userDao.updatePassword(user.get().getEmail(), passwordEncoder.encode(password));
    }

    @Transactional
    @Override
    public void sendRecoverPasswordToken(final String email) {
        final Optional<User> user = userDao.findByEmail(email);
        if (user.isEmpty())
            return;
        userDao.updatePasswordToken(user.get().getId(), generateToken(1));
        emailService.sendUserPasswordResetEmail(user.get(), LocaleContextHolder.getLocale());
    }

    @Transactional
    @Override
    public void updatePreferredLanguage(final int id, final String language) {
        if (!language.equals("es") && !language.equals("en"))
            throw new IllegalArgumentException("Invalid language");
        userDao.updatePreferredLanguage(id, language);
    }

    @Transactional
    @Override
    public void patchUser(final int id, final String firstName, final String lastName, final String locationUri, final String password, final String language, final Integer blockLevel) {
        final User user = userDao.findById(id).orElseThrow(UserNotFoundException::new);

        if (firstName != null || lastName != null || locationUri != null) {
            final String finalFirstName = firstName != null ? firstName : user.getFirstName();
            final String finalLastName = lastName != null ? lastName : user.getLastName();
            Location finalLocation = user.getLocation();
            if (locationUri != null) {
                final int locationId = extractIdFromUri(locationUri);
                finalLocation = locationService.findById(locationId).orElseThrow(LocationNotFoundException::new);
            }
            userDao.edit(id, finalFirstName, finalLastName, finalLocation, user.getBlockLevel(), user.getBlockedUntil());
        }

        if (password != null)
            userDao.updatePassword(user.getEmail(), passwordEncoder.encode(password));

        if (language != null) {
            if (!language.equals("es") && !language.equals("en")) {
                throw new IllegalArgumentException("Invalid language");
            }
            userDao.updatePreferredLanguage(id, language);
        }

        if (blockLevel != null && !blockLevel.equals(user.getBlockLevel())) {
            Date blockedUntil = switch (blockLevel) {
                case 0 -> null;
                case 1 -> Date.from(Instant.now().plusSeconds(7 * 24 * 60 * 60));
                case 2 -> Date.from(Instant.now().plusSeconds(2 * 7 * 24 * 60 * 60));
                case 3 -> Date.from(Instant.now().plusSeconds(4 * 7 * 24 * 60 * 60));
                case 4 -> null;
                default -> throw new IllegalStateException("Unexpected blockLevel value: " + blockLevel);
            };
            userDao.edit(id, user.getFirstName(), user.getLastName(), user.getLocation(), blockLevel, blockedUntil);
        }
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<User> getCurrentUser() {
        final Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null)
            return Optional.empty();
        return userDao.findByEmail(auth.getName());
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<User> findById(final int id) {
        return userDao.findById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Optional<User> findByEmail(final String email) {
        return userDao.findByEmail(email);
    }

    @Transactional(readOnly = true)
    @Override
    public Paginator<User> filter(final String search, final Boolean validated, final int page) {
        return userDao.filter(search, validated, page);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isSameLocation(final int userId, final String locationUri) {
        final Optional<User> user = userDao.findById(userId);
        if (user.isEmpty())
            return false;

        final User u = user.get();
        final Location location = u.getLocation();

        if (location == null && (locationUri == null || locationUri.isEmpty()))
            return true;
        if (location == null || locationUri == null || locationUri.isEmpty())
            return false;

        try {
            final int locationIdFromUri = extractIdFromUri(locationUri);
            return location.getId() == locationIdFromUri;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private String generateToken(int hours) {
        String numbers = "0123456789";
        Random random = new Random();
        StringBuilder otp = new StringBuilder();

        for (int i = 0; i < 6; i++) {
            otp.append(numbers.charAt(random.nextInt(numbers.length())));
        }

        final long expirationTime = Instant.now().plus(hours, ChronoUnit.HOURS).toEpochMilli();
        return otp + ":" + expirationTime;
    }

    private int extractIdFromUri(final String uri) {
        if (uri == null || uri.isEmpty()) {
            throw new IllegalArgumentException("URI cannot be null or empty");
        }
        String[] parts = uri.split("/");
        String lastPart = parts[parts.length - 1];
        try {
            return Integer.parseInt(lastPart);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid URI format: last segment must be a number");
        }
    }

}
