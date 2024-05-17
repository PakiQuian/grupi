package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.CompanyDao;
import ar.edu.itba.paw.models.db.Company;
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
public class CompanyJdbcDao implements CompanyDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    private final static RowMapper<Company> ROW_MAPPER = (rs, rowNum) -> new Company(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("address"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getBoolean("active"),
            rs.getObject("image_id", Integer.class)
    );

    @Autowired
    public CompanyJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("companies")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Company create(final String name, final String address, final String email, final String phone, final int imageId) {
        final Map<String, Object> args = new HashMap<>();
        args.put("name", name);
        args.put("address", address);
        args.put("email", email);
        args.put("phone", phone);
        args.put("active", false);
        args.put("image_id", imageId);
        final Number companyId = simpleJdbcInsert.executeAndReturnKey(args);
        return new Company(companyId.intValue(), name, address, email, phone, false, imageId);
    }

    @Override
    public Optional<Company> findById(final int id) {
        final List<Company> companies = jdbcTemplate.query("SELECT * FROM companies WHERE id=?", ROW_MAPPER, id);
        return companies.stream().findFirst();
    }

    @Override
    public List<Company> getAll() {
        return jdbcTemplate.query("SELECT * FROM companies", ROW_MAPPER);
    }

}