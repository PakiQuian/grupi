package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.CustomerDao;
import ar.edu.itba.paw.models.Customer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

@Repository
public class CustomerJdbcDao implements CustomerDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    private final static RowMapper<Customer> ROW_MAPPER = (rs, rowNum) -> new Customer(
            rs.getLong("id"),
            rs.getString("email"),
            rs.getString("password"),
            rs.getString("address")
    );

    @Autowired
    public CustomerJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("customer")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Customer create(final String email, final String password, final String address) {
        final Map<String, Object> args = new HashMap<>();
        args.put("email", email);
        args.put("password", password);
        args.put("address", address);

        final Number customerId = simpleJdbcInsert.executeAndReturnKey(args);
        return new Customer(customerId.longValue(), email, password, address);
    }

    @Override
    public Optional<Customer> findById(final long id) {
        final List<Customer> customers = jdbcTemplate.query("SELECT * FROM customer WHERE id=?", ROW_MAPPER, id);
        return customers.stream().findFirst();
    }

    @Override
    public Optional<Customer> findByEmail(final String email) {
        final List<Customer> customers = jdbcTemplate.query("SELECT * FROM customer WHERE email=?", ROW_MAPPER, email);
        return customers.stream().findFirst();
    }

    @Override
    public void updatePassword(final String email, final String password) {
        jdbcTemplate.update("UPDATE customer SET password=? WHERE email=?", password, email);
    }

}
