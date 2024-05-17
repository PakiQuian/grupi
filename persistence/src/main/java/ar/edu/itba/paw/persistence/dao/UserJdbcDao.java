package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.UserDao;
import ar.edu.itba.paw.models.db.Company;
import ar.edu.itba.paw.models.db.Location;
import ar.edu.itba.paw.models.db.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class UserJdbcDao implements UserDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    private final static RowMapper<User> ROW_MAPPER = (rs, rowNum) -> {
        Company company = rs.getObject("company_id", Integer.class) == null ? null : new Company(
                rs.getInt("company_id"),
                rs.getString("company_name"),
                rs.getString("address"),
                rs.getString("company_email"),
                rs.getString("phone"),
                rs.getBoolean("active"),
                rs.getObject("image_id", Integer.class)
        );
        return new User(
                rs.getInt("id"),
                rs.getString("email"),
                rs.getString("password"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                company,
                new Location(
                        rs.getInt("location_id"),
                        rs.getString("location_name")
                )
        );
    };

    private static final String BASE_QUERY = "SELECT u.id, u.email, u.password, u.first_name, u.last_name, " +
            "c.id AS company_id, c.name AS company_name, c.address, c.email AS company_email, c.phone, c.active, c.image_id, " +
            "l.id AS location_id, l.name AS location_name " +
            "FROM locations l, users u LEFT OUTER JOIN companies c ON u.company_id = c.id " +
            "WHERE u.location_id = l.id %s";

    @Autowired
    public UserJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("users")
                .usingGeneratedKeyColumns("id");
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
        final Map<String, Object> args = new HashMap<>();
        args.put("email", email);
        args.put("password", password);
        args.put("first_name", firstName);
        args.put("last_name", lastName);
        args.put("company_id", companyId);
        args.put("location_id", locationId);

        final Number customerId = simpleJdbcInsert.executeAndReturnKey(args);
        return new User(customerId.intValue(), email, password, firstName, lastName, companyId, locationId);
    }

    @Override
    public void edit(final int id, final String firstName, final String lastName, final Integer companyId, final Integer locationId) {
        jdbcTemplate.update(
                "UPDATE users SET first_name=?, last_name=?, company_id=?, location_id=? WHERE id=?",
                firstName, lastName, companyId, locationId, id
        );
    }

    @Override
    public void updatePassword(final String email, final String password) {
        jdbcTemplate.update("UPDATE users SET password=? WHERE email=?", password, email);
    }

    @Override
    public Optional<User> findById(final int id) {
        final String query = String.format(BASE_QUERY, "AND u.id=?");
        final List<User> users = jdbcTemplate.query(query, ROW_MAPPER, id);
        return users.stream().findFirst();
    }

    @Override
    public Optional<User> findByEmail(final String email) {
        final String query = String.format(BASE_QUERY, "AND u.email=?");
        final List<User> users = jdbcTemplate.query(query, ROW_MAPPER, email);
        return users.stream().findFirst();
    }

}
