package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.UserDao;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;

@Repository
public class UserDaoJpa implements UserDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public User create(String email, String password, String firstName, String lastName, Location location, boolean validated, String token, boolean admin) {
        final User user = new User(email, password, firstName, lastName, location, validated, token, admin);
        entityManager.persist(user);
        return user;
    }

    @Override
    public void edit(int id, String firstName, String lastName, Location location) {
        User user = entityManager.find(User.class, id);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setLocation(location);
    }

    @Override
    public void updatePassword(String email, String password) {
        User user = findByEmail(email).orElseThrow();
        user.setPassword(password);
    }

    @Override
    public void updateToken(int id, String token) {
        User user = entityManager.find(User.class, id);
        user.setToken(token);
    }

    @Override
    public void validateAccount(final int id) {
        User user = entityManager.find(User.class, id);
        user.setValidated(true);
        user.setToken(null);
    }

    @Override
    public Optional<User> findById(int id) {
        return Optional.ofNullable(entityManager.find(User.class, id));
    }

    @Override
    public Optional<User> findByEmail(String email) {
        TypedQuery<User> query = entityManager.createQuery("from User where email = :email", User.class);
        query.setParameter("email", email);
        return query.getResultList().stream().findFirst();
    }

    @Override
    public Optional<User> findByToken(final String token) {
        TypedQuery<User> query = entityManager.createQuery("from User where token = :token", User.class);
        query.setParameter("token", token);
        return query.getResultList().stream().findFirst();
    }

    @Override
    public List<User> getAll() {
        return entityManager.createQuery("from User", User.class).getResultList();
    }


}
