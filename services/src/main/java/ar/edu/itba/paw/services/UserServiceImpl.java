package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.dao.UserDao;
import ar.edu.itba.paw.interfaces.service.UserService;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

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
            final Company company,
            final Location location
    ) {
        return userDao.create(email, passwordEncoder.encode(password), firstName, lastName, company, location);
    }

    @Transactional
    @Override
    public void edit(final int id, final String firstName, final String lastName, final Integer companyId, final Integer locationId) {
        userDao.edit(id, firstName, lastName, companyId, locationId);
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

}
