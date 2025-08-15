package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.UserDao;
import ar.edu.itba.paw.interfaces.exception.UserNotFoundException;
import ar.edu.itba.paw.interfaces.service.EmailService;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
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

    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(final UserDao userDao, final EmailService emailService) {
        this.userDao = userDao;
        this.emailService = emailService;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Transactional
    @Override
    public User create(final String email, final String password, final String firstName, final String lastName, final Location location) {
        final User user = userDao.create(email, passwordEncoder.encode(password), firstName, lastName, location, false, generateToken(24) + ":v", false, 0, null);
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
    public boolean changePassword(int id, String oldPassword, String newPassword) {
        final Optional<User> user = userDao.findById(id);

        if (user.isPresent() && passwordEncoder.matches(oldPassword, user.get().getPassword())) {
            userDao.updatePassword(user.get().getEmail(), passwordEncoder.encode(newPassword));
            return true;
        }

        return false;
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
    public ValidationType validateAccount(final String token) {
        if (token == null || token.isEmpty()) {
            return ValidationType.INVALID_TOKEN;
        }

        final Optional<User> user = userDao.findByToken(token);
        if (user.isEmpty()) {
            return ValidationType.INVALID_TOKEN;
        }

        if (user.get().isValidated()) {
            return ValidationType.VALIDATED;
        }

        final String[] tokenSplit = token.split(":");

        if (!tokenSplit[2].equals("v") || !user.get().getToken().equals(token)) {
            return ValidationType.INVALID_TOKEN;
        }

        final Instant now = Instant.now();
        final Instant expirationTime = Instant.ofEpochMilli(Long.parseLong(tokenSplit[1]));

        if (now.isAfter(expirationTime)) {
            return ValidationType.EXPIRED_TOKEN;
        }

        userDao.validateAccount(user.get().getId());
        return ValidationType.VALIDATED;
    }

    @Transactional
    @Override
    public void resendValidationEmail(final int id) {
        userDao.updateToken(id, generateToken(24) + ":v");
        emailService.sendValidationTokenEmail(userDao.findById(id).orElseThrow(UserNotFoundException::new), LocaleContextHolder.getLocale());
    }

    @Transactional
    @Override
    public ValidationType recoverPassword(final String token, final String password) {
        if (token == null || token.isEmpty()) {
            return ValidationType.INVALID_TOKEN;
        }

        final Optional<User> user = userDao.findByToken(token);
        final String[] tokenSplit = token.split(":");

        if (!tokenSplit[2].equals("r") || user.isEmpty()) {
            return ValidationType.INVALID_TOKEN;
        }

        final Instant now = Instant.now();
        final Instant expirationTime = Instant.ofEpochMilli(Long.parseLong(tokenSplit[1]));

        if (now.isAfter(expirationTime)) {
            return ValidationType.EXPIRED_TOKEN;
        }

        userDao.updatePassword(user.get().getEmail(), passwordEncoder.encode(password));
        userDao.validateAccount(user.get().getId());
        return ValidationType.VALIDATED;
    }

    @Transactional
    @Override
    public void sendRecoverPasswordToken(final String email) {
        final Optional<User> user = userDao.findByEmail(email);
        if (user.isEmpty()) {
            return;
        }
        userDao.updateToken(user.get().getId(), generateToken(1) + ":r");
        emailService.sendUserPasswordResetEmail(user.get(), LocaleContextHolder.getLocale());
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
    public Paginator<User> filter(final QueryArguments conditions, final int page) {
        return userDao.filter(conditions, page);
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

}
