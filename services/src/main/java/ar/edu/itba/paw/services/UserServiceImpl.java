package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.UserDao;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(final UserDao userDao) {
        this.userDao = userDao;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Transactional
    @Override
    public User create(
            final String email,
            final String password,
            final String firstName,
            final String lastName,
            final Location location
    ) {
        UUID uuid = UUID.randomUUID();
        Instant expirationInstant = Instant.now().plus(24, ChronoUnit.HOURS);
        long expirationTimeMillis = expirationInstant.toEpochMilli();
        String token = uuid.toString() + ":" + expirationTimeMillis;
        return userDao.create(email, passwordEncoder.encode(password), firstName, lastName, location, token);
    }

    @Transactional
    @Override
    public void edit(final int id, final String firstName, final String lastName, final Location location) {
        userDao.edit(id, firstName, lastName, location);
    }

    @Transactional
    @Override
    public boolean changePassword(int id, String oldPassword, String newPassword) {
        final Optional<User> user = userDao.findById(id);
        if (user.isPresent() && passwordEncoder.matches(oldPassword, user.get().getPassword())) {
            userDao.updatePassword(user.get().getEmail(), newPassword);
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
    public Optional<User> findByToken(final String token) {
        return userDao.findByToken(token);
    }

    @Transactional
    @Override
    public boolean verifyAccount(final String token) {
        final Optional<User> user = userDao.findByToken(token);
        if (user.isPresent()) {
            String[] parts = token.split(":");
            if (parts.length != 2) {
                return false;
            }
            long expirationTime = Long.parseLong(parts[1]);

            Instant now = Instant.now();
            Instant expirationInstant = Instant.ofEpochMilli(expirationTime);

            if(now.isBefore(expirationInstant)){
                user.get().setEnabled(true);
                user.get().setToken(null);
                return true;
            }

        }
        return false;
    }

}
