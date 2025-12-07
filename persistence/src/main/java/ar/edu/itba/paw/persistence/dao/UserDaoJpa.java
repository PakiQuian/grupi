package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.UserDao;
import ar.edu.itba.paw.interfaces.exception.UserNotFoundException;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import ar.edu.itba.paw.models.querybuilder.QueryArguments;
import ar.edu.itba.paw.persistence.querybuilder.QueryBuilder;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public class UserDaoJpa implements UserDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public User create(String email, String password, String firstName, String lastName, Location location, boolean isCompany, boolean validated, String validationToken, String passwordToken, boolean admin, final int blockLevel, final Date blockedUntil, final String preferredLanguage) {
        final User user = new User(email, password, firstName, lastName, location, isCompany, validated, validationToken, passwordToken, admin, blockLevel, blockedUntil);
        user.setPreferredLanguage(preferredLanguage != null ? preferredLanguage : "en");
        entityManager.persist(user);
        return user;
    }

    @Override
    public void edit(int id, String firstName, String lastName, Location location, int blockLevel, Date blockedUntil) {
        User user = entityManager.find(User.class, id);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setLocation(location);
        user.setBlockLevel(blockLevel);
        user.setBlockedUntil(blockedUntil);
    }

    @Override
    public void updatePasswordToken(int id, String token) {
        User user = entityManager.find(User.class, id);
        user.setPasswordToken(token);
    }

    @Override
    public void updatePassword(String email, String password) {
        User user = findByEmail(email).orElseThrow(UserNotFoundException::new);
        user.setPassword(password);
        user.setPasswordToken(null);
    }

    @Override
    public void updateValidationToken(int id, String token) {
        User user = entityManager.find(User.class, id);
        user.setValidationToken(token);
    }

    @Override
    public void updatePreferredLanguage(final int id, final String language) {
        final User user = entityManager.find(User.class, id);
        if (user != null) {
            user.setPreferredLanguage(language);
        }
    }

    @Override
    public void validateAccount(final int id) {
        User user = entityManager.find(User.class, id);
        user.setValidated(true);
        user.setValidationToken(null);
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
        TypedQuery<User> query = entityManager.createQuery("from User where validationToken = :token", User.class);
        query.setParameter("token", token);
        return query.getResultList().stream().findFirst();
    }

    @Override
    public Paginator<User> filter(final QueryArguments conditions, final int page) {
        String query = "SELECT id FROM (" +
                "    SELECT id, email, first_name, last_name, location_id, validation_token, password_token, validated, admin, block_level, blocked_until, " +
                "    CONCAT(first_name, ' ', last_name) AS full_name FROM users" +
                ") users WHERE admin = false " +
                QueryBuilder.buildWhereQuery(conditions, true) +
                " ORDER BY full_name, email";
        Query paginatorQuery = entityManager.createNativeQuery(query);
        QueryBuilder.setParameters(paginatorQuery, conditions);

        long countResults = paginatorQuery.getResultList().size();

        return getUserPaginator(page, paginatorQuery, (int) countResults);
    }

    private Paginator<User> getUserPaginator(final int page, final Query paginatorQuery, final int countResult) {
        paginatorQuery.setFirstResult(page * Paginator.DEFAULT_PAGE_SIZE);
        paginatorQuery.setMaxResults(Paginator.DEFAULT_PAGE_SIZE);

        @SuppressWarnings("unchecked")
        List<Integer> paginatedIdsList = paginatorQuery.getResultList();

        String orderedQuery = "from User r where id in :ids_list order by fullName, email";
        TypedQuery<User> query = entityManager.createQuery(orderedQuery, User.class);
        query.setParameter("ids_list", paginatedIdsList);

        return new Paginator<>(query.getResultList(), page, Paginator.DEFAULT_PAGE_SIZE, countResult);
    }

}
