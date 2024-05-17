package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.dao.LocationDao;
import ar.edu.itba.paw.models.db.Location;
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
public class LocationJdbcDao implements LocationDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    private final static RowMapper<Location> ROW_MAPPER = (rs, rowNum) -> new Location(
            rs.getInt("id"),
            rs.getString("name")
    );

    @Autowired
    public LocationJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("locations")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Location create(final String name) {
        final Map<String, Object> args = new HashMap<>();
        args.put("name", name);

        final Number locationId = simpleJdbcInsert.executeAndReturnKey(args);
        return new Location(locationId.intValue(), name);
    }

    @Override
    public Optional<Location> findById(final int id) {
        final List<Location> location = jdbcTemplate.query("SELECT * FROM locations WHERE id=? ORDER BY name", ROW_MAPPER, id);
        return location.stream().findFirst();
    }

    @Override
    public List<Location> getAll() {
        return jdbcTemplate.query("SELECT * FROM locations ORDER BY name", ROW_MAPPER);
    }

}
