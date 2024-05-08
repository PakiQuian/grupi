package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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

    @Override
    public User create(
            final String email,
            final String password,
            final String firstName,
            final String lastName,
            final Integer companyId,
            final Integer locationId
    ) {
        return userDao.create(email, passwordEncoder.encode(password), firstName, lastName, companyId, locationId);
    }

    @Override
    public Optional<User> findById(final int id) {
        return userDao.findById(id);
    }

    @Override
    public Optional<User> findByEmail(final String email) {
        return userDao.findByEmail(email);
    }

    @Override
    public void updatePassword(final String email, final String password) {
        userDao.updatePassword(email, passwordEncoder.encode(password));
    }

    @Override
    public boolean changePassword(int id, String oldPassword, String newPassword) {
        final Optional<User> user = userDao.findById(id);
        if (user.isPresent() && passwordEncoder.matches(oldPassword, user.get().getPassword())) {
            userDao.updatePassword(user.get().getEmail(), newPassword);
            return true;
        }
        return false;
    }

    @Override
    public void edit(final int id, final String firstName, final String lastName, final Integer companyId, final Integer locationId) {
        userDao.edit(id, firstName, lastName, companyId, locationId);
    }

    @Override
    public void editUser(final int id, final String firstName, final String lastName, final Integer locationId) {
        userDao.editUser(id, firstName, lastName, locationId);
    }

}
