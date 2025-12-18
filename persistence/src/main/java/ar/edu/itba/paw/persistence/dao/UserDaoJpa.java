package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.UserDao;
import ar.edu.itba.paw.interfaces.exception.UserNotFoundException;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;
import ar.edu.itba.paw.models.paginator.Paginator;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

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
        user.setPreferredLanguage(language);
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
    public Paginator<User> filter(final String search, final Boolean validated, final int page) {
        String sql = "SELECT id FROM users ";
        String countSql = "SELECT count(*) FROM users ";

        StringBuilder extra = new StringBuilder(" WHERE admin = false ");

        if (validated != null) {
            extra.append("AND validated = :validated ");
        }

        if (search != null && !search.trim().isEmpty()) {
            extra.append("AND (lower(CONCAT(first_name,  ' ', last_name)) LIKE lower(:search) OR lower(email) LIKE lower(:search)) ");
        }

        Query countQuery = entityManager.createNativeQuery(countSql + extra);

        String orderBy = " ORDER BY first_name, last_name, email";
        Query query = entityManager.createNativeQuery(sql + extra + orderBy);

        if (validated != null) {
            countQuery.setParameter("validated", validated);
            query.setParameter("validated", validated);
        }

        if (search != null && !search.trim().isEmpty()) {
            String searchParam = "%" + sanitize(search) + "%";
            countQuery.setParameter("search", searchParam);
            query.setParameter("search", searchParam);
        }

        long countResults = ((Number) countQuery.getSingleResult()).longValue();

        query.setFirstResult(page * Paginator.DEFAULT_PAGE_SIZE);
        query.setMaxResults(Paginator.DEFAULT_PAGE_SIZE);

        List<User> userList = getUsersList(query);

        return new Paginator<>(userList, page, Paginator.DEFAULT_PAGE_SIZE, (int) countResults);
    }

    private List<User> getUsersList(Query paginatorQuery) {
        @SuppressWarnings("unchecked")
        List<Integer> paginatedIdsList = paginatorQuery.getResultList();

        if (paginatedIdsList.isEmpty()) {
            return Collections.emptyList();
        }

        String orderedQuery = "FROM User WHERE id IN :ids_list ORDER BY firstName, lastName, email";

        TypedQuery<User> query = entityManager.createQuery(orderedQuery, User.class);
        query.setParameter("ids_list", paginatedIdsList);

        return query.getResultList();
    }

    private String sanitize(String str) {
        return str.replaceAll("%", "\\%")
                .replaceAll("_", "\\_");
    }

}
