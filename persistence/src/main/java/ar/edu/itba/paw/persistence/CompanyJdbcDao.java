package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.CompanyDao;
import ar.edu.itba.paw.models.Company;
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
public class CompanyJdbcDao implements CompanyDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    private final static RowMapper<Company> ROW_MAPPER =
            (rs, rowNum) -> new Company(rs.getLong("id"), rs.getString("name"));

    @Autowired
    public CompanyJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate).withTableName("company")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Company create(final String name) {
        final Map<String, Object> args = new HashMap<>();
        args.put("name", name);

        final Number companyId = simpleJdbcInsert.executeAndReturnKey(args);
        return new Company(companyId.longValue(), name);
    }

    @Override
    public Optional<Company> findById(final long id) {
        final List<Company> companies =
                jdbcTemplate.query("SELECT * FROM company WHERE id=?", ROW_MAPPER, id);
        return companies.stream().findFirst();
    }

    @Override
    public Optional<Company> findByName(final String name) {
        final List<Company> companies =
                jdbcTemplate.query("SELECT * FROM company WHERE name=?", ROW_MAPPER, name);
        return companies.stream().findFirst();
    }
}
