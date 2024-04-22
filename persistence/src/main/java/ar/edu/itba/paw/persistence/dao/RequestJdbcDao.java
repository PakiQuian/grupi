package ar.edu.itba.paw.persistence.dao;

import ar.edu.itba.paw.interfaces.RequestDao;
import ar.edu.itba.paw.models.Pool;
import ar.edu.itba.paw.models.Request;
import ar.edu.itba.paw.models.Request;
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
public class RequestJdbcDao implements RequestDao {

    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert simpleJdbcInsert;

    private final static RowMapper<Request> ROW_MAPPER =
            (rs, rowNum) -> new Request(rs.getLong("id"), rs.getLong("quantity"),
                    rs.getLong("customer_id"), rs.getLong("pool_id"));

    @Autowired
    public RequestJdbcDao(final DataSource ds) {
        jdbcTemplate = new JdbcTemplate(ds);
        simpleJdbcInsert = new SimpleJdbcInsert(jdbcTemplate).withTableName("request")
                .usingGeneratedKeyColumns("id");
    }

    @Override
    public Request create(final long quantity, final long customerId, final long poolId) {
        final Map<String, Object> args = new HashMap<>();
        args.put("quantity", quantity);
        args.put("customer_id", customerId);
        args.put("pool_id", poolId);

        final Number requestId = simpleJdbcInsert.executeAndReturnKey(args);
        return new Request(requestId.longValue(), quantity, customerId, poolId);
    }

    @Override
    public Optional<Request> findById(final long id) {
        final List<Request> requests =
                jdbcTemplate.query("SELECT * FROM request WHERE id=?", ROW_MAPPER, id);
        return requests.stream().findFirst();
    }
    @Override
    public List<Request> getRequests(final long poolId){
        final List<Request> list = jdbcTemplate.query("SELECT * FROM request WHERE pool_id=? ", ROW_MAPPER, poolId);
        if (list.isEmpty())
            return null;
        return list;
    }
}
